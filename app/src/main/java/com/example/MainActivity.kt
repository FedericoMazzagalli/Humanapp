package com.example

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.core.content.ContextCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ui.MusicViewModel
import com.example.ui.components.AddToPlaylistDialog
import com.example.ui.components.BottomNavBar
import com.example.ui.components.CreatePlaylistDialog
import com.example.ui.components.EditLyricsDialog
import com.example.ui.components.FullPlayer
import com.example.ui.components.MiniPlayer
import com.example.ui.components.QueueBottomSheet
import com.example.ui.components.SleepTimerDialog
import com.example.ui.screens.EqualizerScreen
import com.example.ui.screens.FoldersScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.theme.LocalMusicTheme

class MainActivity : ComponentActivity() {

    private var onPermissionGrantedCallback: (() -> Unit)? = null

    private val permissionLauncher = registerForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        val granted = permissions.values.any { it }
        if (granted) {
            onPermissionGrantedCallback?.invoke()
        } else {
            Toast.makeText(
                this,
                "Se requiere acceso al almacenamiento para escanear archivos de audio.",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        setContent {
            LocalMusicTheme {
                val viewModel: MusicViewModel = viewModel()
                MainAppContent(
                    viewModel = viewModel,
                    onRequestPermissions = { callback ->
                        onPermissionGrantedCallback = callback
                        val requiredPermissions = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            arrayOf(Manifest.permission.READ_MEDIA_AUDIO)
                        } else {
                            arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)
                        }
                        permissionLauncher.launch(requiredPermissions)
                    }
                )
            }
        }
    }
}

@Composable
fun MainAppContent(
    viewModel: MusicViewModel,
    onRequestPermissions: (() -> Unit) -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val playerState by viewModel.playerState.collectAsStateWithLifecycle()

    val allTracks by viewModel.allTracks.collectAsStateWithLifecycle()
    val favoriteTracks by viewModel.favoriteTracks.collectAsStateWithLifecycle()
    val filteredTracks by viewModel.filteredTracks.collectAsStateWithLifecycle()
    val allPlaylists by viewModel.allPlaylists.collectAsStateWithLifecycle()
    val selectedPlaylistTracks by viewModel.selectedPlaylistTracks.collectAsStateWithLifecycle()
    val allPresets by viewModel.allPresets.collectAsStateWithLifecycle()

    val snackbarHostState = remember { SnackbarHostState() }

    val handleScanClick = {
        val perm = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            Manifest.permission.READ_MEDIA_AUDIO
        } else {
            Manifest.permission.READ_EXTERNAL_STORAGE
        }

        if (ContextCompat.checkSelfPermission(context, perm) == PackageManager.PERMISSION_GRANTED) {
            viewModel.scanLocalMedia()
        } else {
            onRequestPermissions {
                viewModel.scanLocalMedia()
            }
        }
    }

    LaunchedEffect(uiState.scanResultMessage) {
        uiState.scanResultMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.dismissScanResultMessage()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Scaffold(
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            bottomBar = {
                Column {
                    MiniPlayer(
                        playerState = playerState,
                        onPlayPauseClick = { viewModel.playerEngine.togglePlayPause() },
                        onNextClick = { viewModel.playerEngine.nextTrack() },
                        onPrevClick = { viewModel.playerEngine.previousTrack() },
                        onFavoriteToggle = {
                            playerState.currentTrack?.let { viewModel.toggleFavorite(it) }
                        },
                        onExpandFullPlayer = { viewModel.toggleFullPlayerExpanded(true) }
                    )

                    BottomNavBar(
                        selectedTab = uiState.selectedTab,
                        onTabSelected = { viewModel.selectTab(it) }
                    )
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (uiState.selectedTab) {
                    0 -> HomeScreen(
                        filteredTracks = filteredTracks,
                        currentTrackId = playerState.currentTrack?.id,
                        activeFilter = uiState.activeFilter,
                        onFilterSelected = { viewModel.setFilter(it) },
                        onTrackClick = { list, index -> viewModel.playTrackList(list, index) },
                        onFavoriteToggle = { viewModel.toggleFavorite(it) },
                        onScanMediaClick = handleScanClick,
                        onSleepTimerClick = { viewModel.setSleepTimerDialogOpen(true) },
                        onAddToPlaylistClick = { viewModel.openAddToPlaylistDialog(it) },
                        onViewLyricsClick = { viewModel.openEditLyricsDialog(it) }
                    )
                    1 -> SearchScreen(
                        searchQuery = uiState.searchQuery,
                        onSearchQueryChange = { viewModel.setSearchQuery(it) },
                        filteredTracks = filteredTracks,
                        currentTrackId = playerState.currentTrack?.id,
                        onTrackClick = { list, index -> viewModel.playTrackList(list, index) },
                        onFavoriteToggle = { viewModel.toggleFavorite(it) },
                        onAddToPlaylistClick = { viewModel.openAddToPlaylistDialog(it) },
                        onViewLyricsClick = { viewModel.openEditLyricsDialog(it) }
                    )
                    2 -> LibraryScreen(
                        allPlaylists = allPlaylists,
                        allTracks = allTracks,
                        favoriteTracks = favoriteTracks,
                        selectedPlaylistTracks = selectedPlaylistTracks,
                        currentTrackId = playerState.currentTrack?.id,
                        selectedPlaylist = uiState.selectedPlaylist,
                        onPlaylistSelect = { viewModel.selectPlaylist(it) },
                        onDeletePlaylist = { viewModel.deletePlaylist(it) },
                        onRemoveTrackFromPlaylist = { playlistId, track ->
                            viewModel.removeTrackFromPlaylist(playlistId, track)
                        },
                        onTrackClick = { list, index -> viewModel.playTrackList(list, index) },
                        onFavoriteToggle = { viewModel.toggleFavorite(it) },
                        onCreatePlaylistClick = { viewModel.setCreatePlaylistDialogOpen(true) },
                        onAddToPlaylistClick = { viewModel.openAddToPlaylistDialog(it) },
                        onViewLyricsClick = { viewModel.openEditLyricsDialog(it) }
                    )
                    3 -> EqualizerScreen(
                        isPlaying = playerState.isPlaying,
                        allPresets = allPresets,
                        onPresetSelect = { preset ->
                            viewModel.playerEngine.updateEqualizer(preset.bassBoost, preset.name)
                        },
                        onEqualizerUpdate = { bass, name ->
                            viewModel.playerEngine.updateEqualizer(bass, name)
                        }
                    )
                    4 -> FoldersScreen(
                        allTracks = allTracks,
                        selectedFolder = uiState.selectedFolder,
                        onFolderSelect = { viewModel.selectFolder(it) },
                        currentTrackId = playerState.currentTrack?.id,
                        onTrackClick = { list, index -> viewModel.playTrackList(list, index) },
                        onFavoriteToggle = { viewModel.toggleFavorite(it) },
                        onScanStorageClick = handleScanClick,
                        onAddToPlaylistClick = { viewModel.openAddToPlaylistDialog(it) },
                        onViewLyricsClick = { viewModel.openEditLyricsDialog(it) }
                    )
                }
            }
        }

        // Full Screen Player Overlay
        FullPlayer(
            isExpanded = uiState.isFullPlayerExpanded,
            playerState = playerState,
            onCollapse = { viewModel.toggleFullPlayerExpanded(false) },
            onPlayPauseClick = { viewModel.playerEngine.togglePlayPause() },
            onNextClick = { viewModel.playerEngine.nextTrack() },
            onPrevClick = { viewModel.playerEngine.previousTrack() },
            onSeekTo = { viewModel.playerEngine.seekTo(it) },
            onFavoriteToggle = {
                playerState.currentTrack?.let { viewModel.toggleFavorite(it) }
            },
            onToggleShuffle = { viewModel.playerEngine.toggleShuffle() },
            onCycleRepeatMode = { viewModel.playerEngine.cycleRepeatMode() },
            onSpeedChange = { viewModel.playerEngine.setPlaybackSpeed(it) },
            onToggleVoiceNarration = { viewModel.toggleVoiceNarration() },
            onOpenQueue = { viewModel.setQueueBottomSheetOpen(true) },
            onOpenEqualizer = { viewModel.selectTab(3) },
            onOpenSleepTimer = { viewModel.setSleepTimerDialogOpen(true) },
            onEditLyricsClick = {
                playerState.currentTrack?.let { viewModel.openEditLyricsDialog(it) }
            }
        )

        // Dialogs & Sheets
        if (uiState.isCreatePlaylistDialogOpen) {
            CreatePlaylistDialog(
                onDismiss = { viewModel.setCreatePlaylistDialogOpen(false) },
                onCreate = { name -> viewModel.createPlaylist(name) }
            )
        }

        uiState.trackForAddToPlaylist?.let { track ->
            AddToPlaylistDialog(
                track = track,
                playlists = allPlaylists,
                onDismiss = { viewModel.openAddToPlaylistDialog(null) },
                onSelectPlaylist = { playlist -> viewModel.addTrackToPlaylist(playlist, track) },
                onCreatePlaylistAndAdd = { name -> viewModel.createPlaylistAndAddTrack(name, track) }
            )
        }

        if (uiState.isSleepTimerDialogOpen) {
            SleepTimerDialog(
                onDismiss = { viewModel.setSleepTimerDialogOpen(false) },
                onSetTimer = { minutes -> viewModel.playerEngine.setSleepTimer(minutes) }
            )
        }

        uiState.trackForEditLyrics?.let { track ->
            EditLyricsDialog(
                trackTitle = track.title,
                currentLyrics = track.lyrics,
                onDismiss = { viewModel.openEditLyricsDialog(null) },
                onSave = { newLyrics -> viewModel.updateLyrics(track.id, newLyrics) }
            )
        }

        if (uiState.isQueueBottomSheetOpen) {
            QueueBottomSheet(
                queue = playerState.queue,
                currentTrackId = playerState.currentTrack?.id,
                onTrackSelect = { index ->
                    viewModel.playerEngine.setQueueAndPlay(playerState.queue, index)
                    viewModel.setQueueBottomSheetOpen(false)
                },
                onDismiss = { viewModel.setQueueBottomSheetOpen(false) }
            )
        }
    }
}
