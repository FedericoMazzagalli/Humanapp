package com.example.ui.components

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Equalizer
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lyrics
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material.icons.filled.RecordVoiceOver
import androidx.compose.material.icons.filled.Repeat
import androidx.compose.material.icons.filled.RepeatOne
import androidx.compose.material.icons.filled.Shuffle
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.VoiceOverOff
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.player.PlayerState
import com.example.player.RepeatMode
import com.example.ui.theme.CharcoalBackground
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalDivider
import com.example.ui.theme.CharcoalSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VibrantOrange

@Composable
fun FullPlayer(
    isExpanded: Boolean,
    playerState: PlayerState,
    onCollapse: () -> Unit,
    onPlayPauseClick: () -> Unit,
    onNextClick: () -> Unit,
    onPrevClick: () -> Unit,
    onSeekTo: (Long) -> Unit,
    onFavoriteToggle: () -> Unit,
    onToggleShuffle: () -> Unit,
    onCycleRepeatMode: () -> Unit,
    onSpeedChange: (Float) -> Unit,
    onToggleVoiceNarration: () -> Unit,
    onOpenQueue: () -> Unit,
    onOpenEqualizer: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onEditLyricsClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler(enabled = isExpanded) {
        onCollapse()
    }

    AnimatedVisibility(
        visible = isExpanded && playerState.currentTrack != null,
        enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
        exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        modifier = modifier
    ) {
        val track = playerState.currentTrack ?: return@AnimatedVisibility
        val isGuided = track.id >= 200L || track.genre?.contains("Experiencias", ignoreCase = true) == true

        var showLyricsOverlay by remember(track.id) { mutableStateOf(isGuided) }
        var showSpeedMenu by remember { mutableStateOf(false) }
        var isScrubbing by remember { mutableStateOf(false) }
        var scrubPosition by remember { mutableFloatStateOf(0f) }

        val artScale by animateFloatAsState(
            targetValue = if (playerState.isPlaying) 1.0f else 0.92f,
            animationSpec = tween(durationMillis = 400),
            label = "artScale"
        )

        Surface(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .pointerInput(Unit) {
                    detectVerticalDragGestures { _, dragAmount ->
                        if (dragAmount > 20f) {
                            onCollapse()
                        }
                    }
                }
                .testTag("full_player_screen"),
            color = CharcoalBackground
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                CharcoalSurfaceVariant,
                                CharcoalBackground,
                                CharcoalBackground
                            )
                        )
                    )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp)
                        .padding(top = 8.dp, bottom = 20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Top Bar
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onCollapse,
                            modifier = Modifier.testTag("collapse_full_player")
                        ) {
                            Icon(
                                imageVector = Icons.Default.KeyboardArrowDown,
                                contentDescription = "Minimizar reproductor",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(30.dp)
                            )
                        }

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(
                                text = if (isGuided) "EXPERIENCIA GUIADA" else "BÓVEDA HUMANAPP",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 1.2.sp
                                ),
                                color = VibrantOrange
                            )
                            Text(
                                text = track.album,
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    fontWeight = FontWeight.SemiBold,
                                    fontSize = 13.sp
                                ),
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(onClick = onOpenQueue) {
                            Icon(
                                imageVector = Icons.Default.QueueMusic,
                                contentDescription = "Cola de reproducción",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Middle Section: Large Album Art OR Script/Lyrics View
                    if (showLyricsOverlay) {
                        val timedLines = remember(track.lyrics) {
                            parseScriptLines(track.lyrics)
                        }
                        val activeLineIdx = timedLines.indexOfLast {
                            it.timestampMs != null && it.timestampMs <= playerState.currentPositionMs
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(24.dp))
                                .background(CharcoalCard)
                                .padding(20.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .verticalScroll(rememberScrollState())
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text(
                                        text = if (isGuided) "Guion de la Experiencia" else "Letra / Notas",
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = VibrantOrange
                                    )
                                    IconButton(onClick = onEditLyricsClick) {
                                        Icon(
                                            imageVector = Icons.Default.Edit,
                                            contentDescription = "Editar guion",
                                            tint = TextSecondary
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                if (timedLines.isEmpty()) {
                                    Text(
                                        text = "No hay texto registrado para esta pista.\nToca el ícono de lápiz para agregar un guion o letra.",
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontSize = 16.sp,
                                            lineHeight = 26.sp
                                        ),
                                        color = TextSecondary,
                                        textAlign = TextAlign.Start
                                    )
                                } else {
                                    timedLines.forEachIndexed { idx, line ->
                                        val isCurrentLine = idx == activeLineIdx && playerState.isPlaying
                                        Text(
                                            text = line.text,
                                            style = MaterialTheme.typography.bodyLarge.copy(
                                                fontSize = if (isCurrentLine) 18.sp else 16.sp,
                                                lineHeight = 26.sp,
                                                fontWeight = if (isCurrentLine) FontWeight.Bold else FontWeight.Normal
                                            ),
                                            color = if (isCurrentLine) VibrantOrange else TextPrimary.copy(alpha = 0.85f),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(vertical = 6.dp)
                                        )
                                    }
                                }
                            }
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .scale(artScale),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(260.dp)
                                    .clip(RoundedCornerShape(24.dp))
                                    .background(CharcoalSurfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                TrackArtworkImage(
                                    artUri = track.artUri,
                                    contentDescription = "Portada completa de ${track.title}",
                                    fallbackIconTint = VibrantOrange,
                                    fallbackIconSize = 90.dp
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Track Title, Artist, Favorite, Guion Toggle
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = track.title,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 21.sp
                                ),
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = if (playerState.isVoiceSpeaking) "${track.artist} • Voz guía activa" else track.artist,
                                style = MaterialTheme.typography.bodyMedium,
                                color = if (playerState.isVoiceSpeaking) VibrantOrange else TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconButton(onClick = { showLyricsOverlay = !showLyricsOverlay }) {
                                Icon(
                                    imageVector = Icons.Default.Lyrics,
                                    contentDescription = "Mostrar u ocultar guion",
                                    tint = if (showLyricsOverlay) VibrantOrange else TextMuted,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                            IconButton(onClick = onFavoriteToggle) {
                                Icon(
                                    imageVector = if (track.isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                                    contentDescription = "Favorita",
                                    tint = if (track.isFavorite) VibrantOrange else TextMuted,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    // Position Scrubbing Slider
                    val currentPos = if (isScrubbing) scrubPosition else playerState.currentPositionMs.toFloat()
                    val totalDuration = playerState.durationMs.coerceAtLeast(1L).toFloat()

                    Column(modifier = Modifier.fillMaxWidth()) {
                        Slider(
                            value = (currentPos / totalDuration).coerceIn(0f, 1f),
                            onValueChange = { percent ->
                                isScrubbing = true
                                scrubPosition = percent * totalDuration
                            },
                            onValueChangeFinished = {
                                isScrubbing = false
                                onSeekTo(scrubPosition.toLong())
                            },
                            colors = SliderDefaults.colors(
                                thumbColor = VibrantOrange,
                                activeTrackColor = VibrantOrange,
                                inactiveTrackColor = CharcoalDivider
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("playback_position_slider")
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = formatDuration(currentPos.toLong()),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                            Text(
                                text = formatDuration(playerState.durationMs),
                                style = MaterialTheme.typography.bodySmall,
                                color = TextMuted
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Playback Control Buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = onToggleShuffle) {
                            Icon(
                                imageVector = Icons.Default.Shuffle,
                                contentDescription = "Aleatorio",
                                tint = if (playerState.isShuffle) VibrantOrange else TextMuted,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        IconButton(onClick = onPrevClick) {
                            Icon(
                                imageVector = Icons.Default.SkipPrevious,
                                contentDescription = "Anterior",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(CircleShape)
                                .background(VibrantOrange)
                                .clickable { onPlayPauseClick() }
                                .testTag("full_player_play_pause"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (playerState.isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = if (playerState.isPlaying) "Pausar" else "Reproducir",
                                tint = CharcoalBackground,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        IconButton(onClick = onNextClick) {
                            Icon(
                                imageVector = Icons.Default.SkipNext,
                                contentDescription = "Siguiente",
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(34.dp)
                            )
                        }

                        IconButton(onClick = onCycleRepeatMode) {
                            Icon(
                                imageVector = when (playerState.repeatMode) {
                                    RepeatMode.REPEAT_ONE -> Icons.Default.RepeatOne
                                    else -> Icons.Default.Repeat
                                },
                                contentDescription = "Modo de repetición",
                                tint = if (playerState.repeatMode != RepeatMode.NONE) VibrantOrange else TextMuted,
                                modifier = Modifier.size(24.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Bottom Action Chips (Voz Guía, Speed, EQ, Sleep Timer)
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Voice Narration Toggle Chip
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (playerState.isVoiceNarrationEnabled) VibrantOrange else CharcoalSurfaceVariant)
                                .clickable { onToggleVoiceNarration() }
                                .padding(horizontal = 12.dp, vertical = 8.dp)
                                .testTag("voice_narration_toggle"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (playerState.isVoiceNarrationEnabled) {
                                    Icons.Default.RecordVoiceOver
                                } else {
                                    Icons.Default.VoiceOverOff
                                },
                                contentDescription = "Alternar voz guía",
                                tint = if (playerState.isVoiceNarrationEnabled) CharcoalBackground else VibrantOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Voz",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (playerState.isVoiceNarrationEnabled) CharcoalBackground else MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Speed Chip
                        Box {
                            Row(
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(CharcoalSurfaceVariant)
                                    .clickable { showSpeedMenu = true }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Speed,
                                    contentDescription = "Velocidad de reproducción",
                                    tint = VibrantOrange,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "${playerState.playbackSpeed}x",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }

                            DropdownMenu(
                                expanded = showSpeedMenu,
                                onDismissRequest = { showSpeedMenu = false },
                                modifier = Modifier.background(CharcoalSurfaceVariant)
                            ) {
                                listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 2.0f).forEach { speed ->
                                    DropdownMenuItem(
                                        text = { Text("${speed}x", color = MaterialTheme.colorScheme.onSurface) },
                                        onClick = {
                                            onSpeedChange(speed)
                                            showSpeedMenu = false
                                        }
                                    )
                                }
                            }
                        }

                        // EQ Chip
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(CharcoalSurfaceVariant)
                                .clickable {
                                    onCollapse()
                                    onOpenEqualizer()
                                }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Equalizer,
                                contentDescription = "Abrir ecualizador",
                                tint = VibrantOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "EQ",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }

                        // Sleep Timer Chip
                        Row(
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (playerState.isSleepTimerActive) VibrantOrange else CharcoalSurfaceVariant)
                                .clickable { onOpenSleepTimer() }
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Default.Timer,
                                contentDescription = "Temporizador",
                                tint = if (playerState.isSleepTimerActive) CharcoalBackground else VibrantOrange,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (playerState.isSleepTimerActive) "${playerState.sleepTimerMinutesLeft}m" else "Timer",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                color = if (playerState.isSleepTimerActive) CharcoalBackground else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }
}

private data class ScriptLine(val timestampMs: Long?, val text: String)

private fun parseScriptLines(raw: String?): List<ScriptLine> {
    if (raw.isNullOrBlank()) return emptyList()
    val regex = Regex("""^\[(\d{1,2}):(\d{2})(?:\.(\d{1,2}))?]\s*(.+)$""")
    return raw.lines().mapNotNull { line ->
        val trimmed = line.trim()
        if (trimmed.isEmpty()) return@mapNotNull null
        val match = regex.find(trimmed)
        if (match != null) {
            val minutes = match.groupValues[1].toLongOrNull() ?: 0L
            val seconds = match.groupValues[2].toLongOrNull() ?: 0L
            val hundredths = match.groupValues[3].padEnd(2, '0').take(2).toLongOrNull() ?: 0L
            ScriptLine((minutes * 60 + seconds) * 1000L + hundredths * 10L, match.groupValues[4].trim())
        } else {
            ScriptLine(null, trimmed)
        }
    }
}
