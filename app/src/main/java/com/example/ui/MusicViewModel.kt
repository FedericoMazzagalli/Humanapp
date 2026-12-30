package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.EqualizerPresetEntity
import com.example.data.local.MusicDatabase
import com.example.data.local.PlaylistEntity
import com.example.data.local.TrackEntity
import com.example.data.repository.MusicRepository
import com.example.player.AudioPlayerEngine
import com.example.player.PlayerState
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class MainUiState(
    val selectedTab: Int = 0, // 0: Inicio, 1: Buscar, 2: Biblioteca, 3: Ecualizador, 4: Carpetas
    val searchQuery: String = "",
    val activeFilter: FilterType = FilterType.ALL,
    val selectedPlaylist: PlaylistEntity? = null,
    val selectedArtist: String? = null,
    val selectedFolder: String? = null,
    val isFullPlayerExpanded: Boolean = false,
    val isScanningMedia: Boolean = false,
    val scanResultMessage: String? = null,
    val isCreatePlaylistDialogOpen: Boolean = false,
    val isSleepTimerDialogOpen: Boolean = false,
    val trackForAddToPlaylist: TrackEntity? = null,
    val trackForEditLyrics: TrackEntity? = null,
    val isQueueBottomSheetOpen: Boolean = false
)

enum class FilterType(val label: String) {
    ALL("Todo"),
    GUIADAS("Guiadas"),
    JUEGOS("Juegos de Imágenes"),
    NARRACIONES("Narraciones"),
    FAVORITES("Favoritas"),
    RECENT("Recientes"),
    MOST_PLAYED("Más escuchadas"),
    MUSIC("Música")
}

@OptIn(ExperimentalCoroutinesApi::class)
class MusicViewModel(application: Application) : AndroidViewModel(application) {

    private val database = MusicDatabase.getDatabase(application)
    val repository = MusicRepository(application, database.musicDao())
    val playerEngine = AudioPlayerEngine(application)

    val playerState: StateFlow<PlayerState> = playerEngine.playerState

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    val allTracks: StateFlow<List<TrackEntity>> = repository.allTracks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val favoriteTracks: StateFlow<List<TrackEntity>> = repository.favoriteTracks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val mostPlayedTracks: StateFlow<List<TrackEntity>> = repository.mostPlayedTracks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val recentlyPlayedTracks: StateFlow<List<TrackEntity>> = repository.recentlyPlayedTracks
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPlaylists: StateFlow<List<PlaylistEntity>> = repository.allPlaylists
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allPresets: StateFlow<List<EqualizerPresetEntity>> = repository.allPresets
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val selectedPlaylistTracks: StateFlow<List<TrackEntity>> = _uiState
        .map { it.selectedPlaylist?.playlistId }
        .distinctUntilChanged()
        .flatMapLatest { playlistId ->
            if (playlistId == null) flowOf(emptyList())
            else repository.getTracksForPlaylist(playlistId)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Combined filtered tracks state
    val filteredTracks: StateFlow<List<TrackEntity>> = combine(
        allTracks,
        favoriteTracks,
        mostPlayedTracks,
        recentlyPlayedTracks,
        _uiState
    ) { tracks, favs, mostPlayed, recent, state ->
        var list = when (state.activeFilter) {
            FilterType.ALL -> tracks
            FilterType.GUIADAS -> tracks.filter {
                it.genre?.contains("Experiencias", true) == true || it.artist.contains("Silo", true)
            }
            FilterType.JUEGOS -> tracks.filter {
                it.album.equals("Juegos de Imágenes", ignoreCase = true) ||
                    it.genre?.contains("Juegos de Imágenes", ignoreCase = true) == true
            }
            FilterType.NARRACIONES -> tracks.filter {
                it.album.equals("Narraciones", ignoreCase = true) ||
                    it.genre?.contains("Narraciones", ignoreCase = true) == true
            }
            FilterType.FAVORITES -> favs
            FilterType.RECENT -> recent
            FilterType.MOST_PLAYED -> mostPlayed
            FilterType.MUSIC -> tracks.filter {
                it.genre?.contains("Experiencias", true) != true && !it.artist.contains("Silo", true)
            }
        }

        if (state.searchQuery.isNotBlank()) {
            val query = state.searchQuery.trim().lowercase()
            list = list.filter {
                it.title.lowercase().contains(query) ||
                    it.artist.lowercase().contains(query) ||
                    it.album.lowercase().contains(query) ||
                    (it.genre != null && it.genre.lowercase().contains(query)) ||
                    it.folderPath.lowercase().contains(query)
            }
        }

        if (state.selectedArtist != null) {
            list = list.filter { it.artist.equals(state.selectedArtist, ignoreCase = true) }
        }

        if (state.selectedFolder != null) {
            list = list.filter { it.folderPath == state.selectedFolder }
        }

        list
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    init {
        viewModelScope.launch {
            repository.populateSampleLibraryIfEmpty()
        }

        playerEngine.onTrackPlayedListener = { track ->
            viewModelScope.launch {
                repository.recordTrackPlayback(track.id)
            }
        }
    }

    fun selectTab(index: Int) {
        _uiState.value = _uiState.value.copy(
            selectedTab = index,
            selectedArtist = null,
            selectedPlaylist = null,
            selectedFolder = null
        )
    }

    fun setSearchQuery(query: String) {
        _uiState.value = _uiState.value.copy(searchQuery = query)
    }

    fun setFilter(filter: FilterType) {
        _uiState.value = _uiState.value.copy(activeFilter = filter)
    }

    fun selectPlaylist(playlist: PlaylistEntity?) {
        _uiState.value = _uiState.value.copy(selectedPlaylist = playlist)
    }

    fun selectArtist(artist: String?) {
        _uiState.value = _uiState.value.copy(selectedArtist = artist)
    }

    fun selectFolder(folder: String?) {
        _uiState.value = _uiState.value.copy(selectedFolder = folder)
    }

    fun toggleFullPlayerExpanded(expanded: Boolean) {
        _uiState.value = _uiState.value.copy(isFullPlayerExpanded = expanded)
    }

    fun playTrackList(tracks: List<TrackEntity>, startIndex: Int) {
        playerEngine.setQueueAndPlay(tracks, startIndex)
    }

    fun toggleVoiceNarration() {
        playerEngine.toggleVoiceNarration()
    }

    fun toggleFavorite(track: TrackEntity) {
        viewModelScope.launch {
            val nextFav = !track.isFavorite
            repository.toggleFavorite(track.id, nextFav)
            playerEngine.refreshCurrentTrack(track.copy(isFavorite = nextFav))
        }
    }

    fun scanLocalMedia() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isScanningMedia = true)
            val count = repository.scanMediaStoreTracks()
            _uiState.value = _uiState.value.copy(
                isScanningMedia = false,
                scanResultMessage = if (count > 0) {
                    "Se encontraron $count pistas de audio locales."
                } else {
                    "No se encontraron nuevos archivos de audio en el dispositivo."
                }
            )
        }
    }

    fun createPlaylist(name: String) {
        viewModelScope.launch {
            val trimmed = name.trim()
            if (trimmed.isNotBlank()) {
                repository.createPlaylist(trimmed)
                _uiState.value = _uiState.value.copy(
                    isCreatePlaylistDialogOpen = false,
                    scanResultMessage = "Playlist «$trimmed» creada."
                )
            } else {
                _uiState.value = _uiState.value.copy(isCreatePlaylistDialogOpen = false)
            }
        }
    }

    fun createPlaylistAndAddTrack(name: String, track: TrackEntity) {
        viewModelScope.launch {
            val trimmed = name.trim()
            if (trimmed.isNotBlank()) {
                val newId = repository.createPlaylist(trimmed)
                repository.addTrackToPlaylist(newId, track.id)
                _uiState.value = _uiState.value.copy(
                    trackForAddToPlaylist = null,
                    scanResultMessage = "«${track.title}» agregada a «$trimmed»."
                )
            }
        }
    }

    fun addTrackToPlaylist(playlist: PlaylistEntity, track: TrackEntity) {
        viewModelScope.launch {
            repository.addTrackToPlaylist(playlist.playlistId, track.id)
            _uiState.value = _uiState.value.copy(
                trackForAddToPlaylist = null,
                scanResultMessage = "«${track.title}» agregada a «${playlist.name}»."
            )
        }
    }

    fun removeTrackFromPlaylist(playlistId: Long, track: TrackEntity) {
        viewModelScope.launch {
            repository.removeTrackFromPlaylist(playlistId, track.id)
            _uiState.value = _uiState.value.copy(
                scanResultMessage = "«${track.title}» quitada de la playlist."
            )
        }
    }

    fun deletePlaylist(playlist: PlaylistEntity) {
        viewModelScope.launch {
            repository.deletePlaylist(playlist.playlistId)
            _uiState.value = _uiState.value.copy(
                selectedPlaylist = null,
                scanResultMessage = "Playlist «${playlist.name}» eliminada."
            )
        }
    }

    fun updateLyrics(trackId: Long, lyrics: String) {
        viewModelScope.launch {
            repository.updateTrackLyrics(trackId, lyrics)
            val current = playerState.value.currentTrack
            if (current != null && current.id == trackId) {
                playerEngine.refreshCurrentTrack(current.copy(lyrics = lyrics))
            }
            _uiState.value = _uiState.value.copy(
                trackForEditLyrics = null,
                scanResultMessage = "Guion actualizado correctamente."
            )
        }
    }

    fun setCreatePlaylistDialogOpen(open: Boolean) {
        _uiState.value = _uiState.value.copy(isCreatePlaylistDialogOpen = open)
    }

    fun setSleepTimerDialogOpen(open: Boolean) {
        _uiState.value = _uiState.value.copy(isSleepTimerDialogOpen = open)
    }

    fun openAddToPlaylistDialog(track: TrackEntity?) {
        _uiState.value = _uiState.value.copy(trackForAddToPlaylist = track)
    }

    fun openEditLyricsDialog(track: TrackEntity?) {
        _uiState.value = _uiState.value.copy(trackForEditLyrics = track)
    }

    fun setQueueBottomSheetOpen(open: Boolean) {
        _uiState.value = _uiState.value.copy(isQueueBottomSheetOpen = open)
    }

    fun dismissScanResultMessage() {
        _uiState.value = _uiState.value.copy(scanResultMessage = null)
    }

    override fun onCleared() {
        super.onCleared()
        playerEngine.release()
    }
}
