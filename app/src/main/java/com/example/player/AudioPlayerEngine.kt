package com.example.player

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.net.Uri
import android.os.Build
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import com.example.data.local.TrackEntity
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.exp
import kotlin.math.sin

enum class RepeatMode { NONE, REPEAT_ALL, REPEAT_ONE }

data class PlayerState(
    val currentTrack: TrackEntity? = null,
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val queue: List<TrackEntity> = emptyList(),
    val queueIndex: Int = -1,
    val isShuffle: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.REPEAT_ALL,
    val playbackSpeed: Float = 1.0f,
    val sleepTimerMinutesLeft: Int = 0,
    val isSleepTimerActive: Boolean = false,
    val bassBoost: Int = 50,
    val equalizerPresetName: String = "Graves Profundos",
    val isVoiceNarrationEnabled: Boolean = true,
    val isVoiceSpeaking: Boolean = false
)

class AudioPlayerEngine(private val context: Context) {

    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private val _playerState = MutableStateFlow(PlayerState())
    val playerState: StateFlow<PlayerState> = _playerState.asStateFlow()

    private var mediaPlayer: MediaPlayer? = null
    private var synthTrack: AudioTrack? = null
    @Volatile
    private var isSynthPlaying = false
    @Volatile
    private var isTtsSpeakingNow = false
    private var synthJob: Job? = null
    private var positionJob: Job? = null
    private var sleepTimerJob: Job? = null

    private var textToSpeech: TextToSpeech? = null
    private var isTtsReady = false
    private var parsedCues: List<Pair<Long, String>> = emptyList()
    private var lastSpokenCueMs: Long = -1L

    // Callbacks
    var onTrackEndedListener: (() -> Unit)? = null
    var onTrackPlayedListener: ((TrackEntity) -> Unit)? = null

    init {
        initTextToSpeech()
        startPositionTracker()
    }

    private fun initTextToSpeech() {
        try {
            textToSpeech = TextToSpeech(context.applicationContext) { status ->
                if (status == TextToSpeech.SUCCESS) {
                    val spanishEs = Locale("es", "ES")
                    val spanishLatam = Locale("es", "419")
                    val result = textToSpeech?.setLanguage(spanishEs)
                    if (result == TextToSpeech.LANG_MISSING_DATA || result == TextToSpeech.LANG_NOT_SUPPORTED) {
                        textToSpeech?.setLanguage(spanishLatam)
                    }
                    textToSpeech?.setPitch(0.95f)
                    textToSpeech?.setSpeechRate(0.88f)
                    textToSpeech?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
                        override fun onStart(utteranceId: String?) {
                            isTtsSpeakingNow = true
                            _playerState.value = _playerState.value.copy(isVoiceSpeaking = true)
                        }

                        override fun onDone(utteranceId: String?) {
                            isTtsSpeakingNow = false
                            _playerState.value = _playerState.value.copy(isVoiceSpeaking = false)
                        }

                        @Deprecated("Deprecated in Java")
                        override fun onError(utteranceId: String?) {
                            isTtsSpeakingNow = false
                            _playerState.value = _playerState.value.copy(isVoiceSpeaking = false)
                        }
                    })
                    isTtsReady = true
                }
            }
        } catch (_: Exception) {
            isTtsReady = false
        }
    }

    fun setQueueAndPlay(tracks: List<TrackEntity>, startIndex: Int) {
        if (tracks.isEmpty() || startIndex !in tracks.indices) return
        _playerState.value = _playerState.value.copy(
            queue = tracks,
            queueIndex = startIndex
        )
        playTrack(tracks[startIndex])
    }

    fun playTrack(track: TrackEntity) {
        stopCurrentPlayback()

        parsedCues = parseTimedLyrics(track.lyrics)
        lastSpokenCueMs = -1L

        _playerState.value = _playerState.value.copy(
            currentTrack = track,
            durationMs = track.durationMs,
            currentPositionMs = 0L,
            isPlaying = true,
            isVoiceSpeaking = false
        )

        onTrackPlayedListener?.invoke(track)

        if (track.contentUri.startsWith("synth://")) {
            playSyntheticAudio(track)
        } else {
            playRealUriAudio(track)
        }

        // Check immediate cue at 0s if present
        checkAndSpeakCue(0L)
    }

    fun refreshCurrentTrack(updatedTrack: TrackEntity) {
        val state = _playerState.value
        val updatedQueue = state.queue.map { if (it.id == updatedTrack.id) updatedTrack else it }
        if (state.currentTrack?.id == updatedTrack.id) {
            parsedCues = parseTimedLyrics(updatedTrack.lyrics)
            _playerState.value = state.copy(currentTrack = updatedTrack, queue = updatedQueue)
        } else {
            _playerState.value = state.copy(queue = updatedQueue)
        }
    }

    private fun playRealUriAudio(track: TrackEntity) {
        try {
            val player = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .build()
                )
                setDataSource(context, Uri.parse(track.contentUri))
                prepare()
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                    playbackParams = playbackParams.setSpeed(_playerState.value.playbackSpeed)
                }
                start()
            }

            player.setOnCompletionListener {
                handlePlaybackCompletion()
            }

            mediaPlayer = player
        } catch (e: Exception) {
            e.printStackTrace()
            // Fallback to soothing synth playback if local URI cannot be decoded
            playSyntheticAudio(track)
        }
    }

    private fun playSyntheticAudio(track: TrackEntity) {
        isSynthPlaying = true
        val sampleRate = 22050
        val minBufferSize = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )

        synthTrack = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setSampleRate(sampleRate)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBufferSize * 2)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        synthTrack?.play()
        startSynthStreamJob(track, sampleRate)
    }

    private fun startSynthStreamJob(track: TrackEntity, sampleRate: Int = 22050) {
        synthJob?.cancel()
        val isGuided = track.id >= 200L || track.genre?.contains("Experiencias", ignoreCase = true) == true
        val baseFreq = when ((track.id % 7).toInt()) {
            0 -> 136.10 // Om resonant drone
            1 -> 146.83 // D3 warm drone
            2 -> 164.81 // E3 serene tone
            3 -> 174.61 // F3 solfeggio calm
            4 -> 196.00 // G3 grounding
            5 -> 220.00 // A3 ambient
            else -> 128.00 // C3 deep calm
        }

        synthJob = scope.launch(Dispatchers.Default) {
            val buffer = ShortArray(1024)
            var sampleIndex = (_playerState.value.currentPositionMs * sampleRate) / 1000L

            while (isActive && isSynthPlaying) {
                val duckFactor = if (isTtsSpeakingNow) 0.45 else 1.0
                for (i in buffer.indices) {
                    val t = sampleIndex.toDouble() / sampleRate
                    val wave = if (isGuided) {
                        // Soothing meditation drone: fundamental + soft fifth + octave shimmer + breathing LFO + gentle singing bowl chime at start
                        val breathLfo = 0.72 + 0.28 * sin(2.0 * Math.PI * 0.08 * t)
                        val fundamental = sin(2.0 * Math.PI * baseFreq * t) * 0.45
                        val fifth = sin(2.0 * Math.PI * (baseFreq * 1.5) * t) * 0.22
                        val warmOctave = sin(2.0 * Math.PI * (baseFreq * 2.0) * t) * 0.12
                        val bowlChime = if (t < 4.5) {
                            sin(2.0 * Math.PI * (baseFreq * 3.0) * t) * exp(-t * 0.9) * 0.25
                        } else 0.0
                        ((fundamental + fifth + warmOctave) * breathLfo + bowlChime) * 7600.0 * duckFactor
                    } else {
                        // Musical offline synth groove
                        val beat = sin(2.0 * Math.PI * 1.8 * t) > 0.35
                        val chordMultiplier = if (sampleIndex % (sampleRate * 2) > sampleRate) 1.25 else 1.0
                        val freq = baseFreq * 1.5 * chordMultiplier
                        val synthWave = sin(2.0 * Math.PI * freq * t) * 0.4 +
                            sin(2.0 * Math.PI * freq * 1.5 * t) * 0.2 +
                            if (beat) sin(2.0 * Math.PI * 65.0 * t) * 0.25 else 0.0
                        synthWave * 13500.0 * duckFactor
                    }

                    buffer[i] = wave.toInt().coerceIn(-32768, 32767).toShort()
                    sampleIndex++
                }

                try {
                    synthTrack?.write(buffer, 0, buffer.size)
                } catch (_: IllegalStateException) {
                    break
                }
            }
        }
    }

    private fun handlePlaybackCompletion() {
        stopTts()
        val state = _playerState.value
        when (state.repeatMode) {
            RepeatMode.REPEAT_ONE -> {
                state.currentTrack?.let { playTrack(it) }
            }
            RepeatMode.REPEAT_ALL -> {
                nextTrack()
            }
            RepeatMode.NONE -> {
                if (state.queueIndex < state.queue.lastIndex) {
                    nextTrack()
                } else {
                    pause()
                }
            }
        }
        onTrackEndedListener?.invoke()
    }

    fun togglePlayPause() {
        val state = _playerState.value
        if (state.currentTrack == null) {
            if (state.queue.isNotEmpty()) {
                setQueueAndPlay(state.queue, 0)
            }
            return
        }

        if (state.isPlaying) {
            pause()
        } else {
            resume()
        }
    }

    fun pause() {
        mediaPlayer?.let {
            if (it.isPlaying) it.pause()
        }
        isSynthPlaying = false
        synthJob?.cancel()
        synthTrack?.pause()
        stopTts()
        _playerState.value = _playerState.value.copy(isPlaying = false, isVoiceSpeaking = false)
    }

    fun resume() {
        val track = _playerState.value.currentTrack ?: return
        _playerState.value = _playerState.value.copy(isPlaying = true)

        if (track.contentUri.startsWith("synth://")) {
            isSynthPlaying = true
            if (synthTrack == null) {
                playSyntheticAudio(track)
            } else {
                synthTrack?.play()
                startSynthStreamJob(track)
            }
        } else {
            mediaPlayer?.let {
                if (!it.isPlaying) it.start()
            } ?: playTrack(track)
        }
    }

    fun nextTrack() {
        val state = _playerState.value
        if (state.queue.isEmpty()) return

        val nextIndex = if (state.isShuffle) {
            state.queue.indices.random()
        } else {
            (state.queueIndex + 1) % state.queue.size
        }

        setQueueAndPlay(state.queue, nextIndex)
    }

    fun previousTrack() {
        val state = _playerState.value
        if (state.queue.isEmpty()) return

        val prevIndex = if (state.currentPositionMs > 3000) {
            state.queueIndex
        } else {
            if (state.queueIndex - 1 < 0) state.queue.lastIndex else state.queueIndex - 1
        }

        setQueueAndPlay(state.queue, prevIndex)
    }

    fun seekTo(positionMs: Long) {
        val track = _playerState.value.currentTrack ?: return
        val validPos = positionMs.coerceIn(0L, track.durationMs)
        _playerState.value = _playerState.value.copy(currentPositionMs = validPos)
        stopTts()
        lastSpokenCueMs = parsedCues.lastOrNull { it.first <= validPos }?.first ?: -1L

        if (!track.contentUri.startsWith("synth://")) {
            mediaPlayer?.seekTo(validPos.toInt())
        }
    }

    fun toggleVoiceNarration() {
        val nextEnabled = !_playerState.value.isVoiceNarrationEnabled
        _playerState.value = _playerState.value.copy(isVoiceNarrationEnabled = nextEnabled)
        if (!nextEnabled) {
            stopTts()
        } else if (_playerState.value.isPlaying) {
            val pos = _playerState.value.currentPositionMs
            val currentCue = parsedCues.lastOrNull { it.first <= pos }
            if (currentCue != null) {
                lastSpokenCueMs = currentCue.first
                speakLine(currentCue.second, currentCue.first)
            }
        }
    }

    fun toggleShuffle() {
        _playerState.value = _playerState.value.copy(isShuffle = !_playerState.value.isShuffle)
    }

    fun cycleRepeatMode() {
        val nextMode = when (_playerState.value.repeatMode) {
            RepeatMode.NONE -> RepeatMode.REPEAT_ALL
            RepeatMode.REPEAT_ALL -> RepeatMode.REPEAT_ONE
            RepeatMode.REPEAT_ONE -> RepeatMode.NONE
        }
        _playerState.value = _playerState.value.copy(repeatMode = nextMode)
    }

    fun setPlaybackSpeed(speed: Float) {
        _playerState.value = _playerState.value.copy(playbackSpeed = speed)
        textToSpeech?.setSpeechRate((0.88f * speed).coerceIn(0.5f, 1.8f))
        mediaPlayer?.let {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                try {
                    it.playbackParams = it.playbackParams.setSpeed(speed)
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }
        }
    }

    fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _playerState.value = _playerState.value.copy(isSleepTimerActive = false, sleepTimerMinutesLeft = 0)
            return
        }

        _playerState.value = _playerState.value.copy(isSleepTimerActive = true, sleepTimerMinutesLeft = minutes)

        sleepTimerJob = scope.launch {
            var left = minutes
            while (left > 0 && isActive) {
                delay(60000L)
                left--
                _playerState.value = _playerState.value.copy(sleepTimerMinutesLeft = left)
            }
            if (isActive) {
                pause()
                _playerState.value = _playerState.value.copy(isSleepTimerActive = false, sleepTimerMinutesLeft = 0)
            }
        }
    }

    fun updateEqualizer(bassBoost: Int, presetName: String) {
        _playerState.value = _playerState.value.copy(
            bassBoost = bassBoost,
            equalizerPresetName = presetName
        )
    }

    private fun startPositionTracker() {
        positionJob = scope.launch {
            while (isActive) {
                delay(500L)
                val state = _playerState.value
                if (state.isPlaying && state.currentTrack != null) {
                    val track = state.currentTrack
                    if (track.contentUri.startsWith("synth://")) {
                        val stepMs = (500L * state.playbackSpeed).toLong().coerceAtLeast(100L)
                        val newPos = (state.currentPositionMs + stepMs).coerceAtMost(track.durationMs)
                        _playerState.value = state.copy(currentPositionMs = newPos)
                        checkAndSpeakCue(newPos)
                        if (newPos >= track.durationMs) {
                            handlePlaybackCompletion()
                        }
                    } else {
                        mediaPlayer?.let { player ->
                            if (player.isPlaying) {
                                val pos = player.currentPosition.toLong()
                                _playerState.value = state.copy(
                                    currentPositionMs = pos,
                                    durationMs = player.duration.toLong()
                                )
                                checkAndSpeakCue(pos)
                            }
                        }
                    }
                }
            }
        }
    }

    private fun checkAndSpeakCue(positionMs: Long) {
        val state = _playerState.value
        if (!state.isPlaying || !state.isVoiceNarrationEnabled || !isTtsReady) return
        val track = state.currentTrack ?: return
        val isGuided = track.id >= 200L || track.genre?.contains("Experiencias", ignoreCase = true) == true
        if (!isGuided) return

        val cue = parsedCues.lastOrNull { it.first <= positionMs } ?: return
        if (cue.first > lastSpokenCueMs) {
            lastSpokenCueMs = cue.first
            speakLine(cue.second, cue.first)
        }
    }

    private fun speakLine(text: String, cueMs: Long) {
        if (!isTtsReady || text.isBlank()) return
        try {
            textToSpeech?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "cue_$cueMs")
        } catch (_: Exception) {
        }
    }

    private fun stopTts() {
        isTtsSpeakingNow = false
        _playerState.value = _playerState.value.copy(isVoiceSpeaking = false)
        try {
            textToSpeech?.stop()
        } catch (_: Exception) {
        }
    }

    private fun parseTimedLyrics(lyrics: String?): List<Pair<Long, String>> {
        if (lyrics.isNullOrBlank()) return emptyList()
        val regex = Regex("""\[(\d{1,2}):(\d{2})(?:\.(\d{1,2}))?]\s*(.+)""")
        return lyrics.lines().mapNotNull { line ->
            val match = regex.find(line.trim()) ?: return@mapNotNull null
            val minutes = match.groupValues[1].toLongOrNull() ?: 0L
            val seconds = match.groupValues[2].toLongOrNull() ?: 0L
            val hundredths = match.groupValues[3].padEnd(2, '0').take(2).toLongOrNull() ?: 0L
            val text = match.groupValues[4].trim()
            if (text.isBlank()) null else ((minutes * 60 + seconds) * 1000L + hundredths * 10L) to text
        }.sortedBy { it.first }
    }

    private fun stopCurrentPlayback() {
        stopTts()
        synthJob?.cancel()
        synthJob = null
        isSynthPlaying = false
        try {
            synthTrack?.apply {
                stop()
                release()
            }
        } catch (_: Exception) {
        }
        synthTrack = null

        try {
            mediaPlayer?.apply {
                if (isPlaying) stop()
                release()
            }
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    fun release() {
        stopCurrentPlayback()
        positionJob?.cancel()
        sleepTimerJob?.cancel()
        try {
            textToSpeech?.shutdown()
        } catch (_: Exception) {
        }
        textToSpeech = null
    }
}
