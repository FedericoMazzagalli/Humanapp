package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.QueueMusic
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.TabRowDefaults
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PlaylistEntity
import com.example.data.local.TrackEntity
import com.example.ui.components.TrackArtworkImage
import com.example.ui.components.TrackRowItem
import com.example.ui.theme.CharcoalBackground
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VibrantOrange

@Composable
fun LibraryScreen(
    allPlaylists: List<PlaylistEntity>,
    allTracks: List<TrackEntity>,
    favoriteTracks: List<TrackEntity>,
    selectedPlaylistTracks: List<TrackEntity>,
    currentTrackId: Long?,
    selectedPlaylist: PlaylistEntity?,
    onPlaylistSelect: (PlaylistEntity?) -> Unit,
    onDeletePlaylist: (PlaylistEntity) -> Unit,
    onRemoveTrackFromPlaylist: (Long, TrackEntity) -> Unit,
    onTrackClick: (List<TrackEntity>, Int) -> Unit,
    onFavoriteToggle: (TrackEntity) -> Unit,
    onCreatePlaylistClick: () -> Unit,
    onAddToPlaylistClick: (TrackEntity) -> Unit,
    onViewLyricsClick: (TrackEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var selectedSubTab by remember { mutableIntStateOf(0) } // 0: Playlists, 1: Artistas, 2: Favoritas
    val subTabs = listOf("Playlists", "Artistas", "Favoritas")

    BackHandler(enabled = selectedPlaylist != null) {
        onPlaylistSelect(null)
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalBackground)
            .testTag("library_screen")
    ) {
        if (selectedPlaylist != null) {
            // Selected Playlist Detail View (Real Room tracks)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    IconButton(onClick = { onPlaylistSelect(null) }) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Volver",
                            tint = VibrantOrange
                        )
                    }
                    Spacer(modifier = Modifier.width(4.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = selectedPlaylist.name,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${selectedPlaylistTracks.size} pistas",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                    if (!selectedPlaylist.isSmart) {
                        IconButton(
                            onClick = { onDeletePlaylist(selectedPlaylist) },
                            modifier = Modifier.testTag("delete_playlist_button")
                        ) {
                            Icon(
                                imageVector = Icons.Default.DeleteOutline,
                                contentDescription = "Eliminar playlist",
                                tint = TextSecondary
                            )
                        }
                    }
                }

                if (selectedPlaylistTracks.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Button(
                        onClick = { onTrackClick(selectedPlaylistTracks, 0) },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = VibrantOrange,
                            contentColor = CharcoalBackground
                        ),
                        shape = RoundedCornerShape(24.dp),
                        modifier = Modifier.testTag("play_all_playlist_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = null,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reproducir todo", fontWeight = FontWeight.Bold)
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (selectedPlaylistTracks.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "Esta playlist está vacía. Abre el menú de opciones (⋮) en cualquier pista para agregarla aquí.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = TextMuted
                        )
                    }
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(bottom = 120.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        itemsIndexed(selectedPlaylistTracks) { index, track ->
                            TrackRowItem(
                                track = track,
                                isPlayingCurrentTrack = track.id == currentTrackId,
                                onTrackClick = { onTrackClick(selectedPlaylistTracks, index) },
                                onFavoriteToggle = { onFavoriteToggle(track) },
                                onAddToPlaylistClick = { onAddToPlaylistClick(track) },
                                onViewLyricsClick = { onViewLyricsClick(track) },
                                onRemoveFromPlaylistClick = {
                                    onRemoveTrackFromPlaylist(selectedPlaylist.playlistId, track)
                                }
                            )
                        }
                    }
                }
            }
        } else {
            // Main Library View with SubTabs
            Column(modifier = Modifier.fillMaxSize()) {
                Spacer(modifier = Modifier.height(16.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 20.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Tu Biblioteca",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )

                    IconButton(
                        onClick = onCreatePlaylistClick,
                        modifier = Modifier.testTag("create_playlist_icon_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Crear playlist",
                            tint = VibrantOrange
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                TabRow(
                    selectedTabIndex = selectedSubTab,
                    containerColor = CharcoalBackground,
                    contentColor = VibrantOrange,
                    indicator = { tabPositions ->
                        TabRowDefaults.SecondaryIndicator(
                            modifier = Modifier.tabIndicatorOffset(tabPositions[selectedSubTab]),
                            color = VibrantOrange
                        )
                    }
                ) {
                    subTabs.forEachIndexed { index, title ->
                        Tab(
                            selected = selectedSubTab == index,
                            onClick = { selectedSubTab = index },
                            text = {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = if (selectedSubTab == index) VibrantOrange else TextSecondary
                                )
                            }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                when (selectedSubTab) {
                    0 -> { // Playlists Grid
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp),
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 120.dp)
                        ) {
                            items(allPlaylists) { playlist ->
                                Card(
                                    modifier = Modifier
                                        .height(148.dp)
                                        .clip(RoundedCornerShape(16.dp))
                                        .clickable { onPlaylistSelect(playlist) }
                                        .testTag("playlist_card_${playlist.playlistId}"),
                                    colors = CardDefaults.cardColors(containerColor = CharcoalCard)
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .padding(14.dp),
                                        verticalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(RoundedCornerShape(10.dp))
                                                .background(CharcoalSurfaceVariant),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            if (playlist.coverArtUri != null) {
                                                TrackArtworkImage(
                                                    artUri = playlist.coverArtUri,
                                                    contentDescription = null,
                                                    fallbackIconTint = VibrantOrange,
                                                    fallbackIconSize = 24.dp
                                                )
                                            } else {
                                                Icon(
                                                    imageVector = Icons.Default.QueueMusic,
                                                    contentDescription = null,
                                                    tint = VibrantOrange,
                                                    modifier = Modifier.size(24.dp)
                                                )
                                            }
                                        }
                                        Column {
                                            Text(
                                                text = playlist.name,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface,
                                                maxLines = 2,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                            Text(
                                                text = if (playlist.isSmart) "Colección destacada" else "Playlist personal",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                    1 -> { // Artists List
                        val artists = allTracks.map { it.artist }.distinct()
                        LazyColumn(
                            contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 120.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(artists) { artist ->
                                val artistTracks = allTracks.filter { it.artist == artist }
                                Card(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .clickable {
                                            if (artistTracks.isNotEmpty()) onTrackClick(artistTracks, 0)
                                        },
                                    colors = CardDefaults.cardColors(containerColor = CharcoalCard)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .padding(12.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(48.dp)
                                                .clip(CircleShape)
                                                .background(CharcoalSurfaceVariant),
                                            contentAlignment = Alignment.Center
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Person,
                                                contentDescription = null,
                                                tint = VibrantOrange,
                                                modifier = Modifier.size(24.dp)
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(14.dp))
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(
                                                text = artist,
                                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                                color = MaterialTheme.colorScheme.onSurface
                                            )
                                            Text(
                                                text = "${artistTracks.size} pistas locales",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = TextSecondary
                                            )
                                        }
                                        Icon(
                                            imageVector = Icons.Default.PlayArrow,
                                            contentDescription = "Reproducir artista",
                                            tint = VibrantOrange
                                        )
                                    }
                                }
                            }
                        }
                    }
                    2 -> { // Favorites List
                        if (favoriteTracks.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(40.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "Aún no tienes pistas favoritas. Toca el ícono de corazón en cualquier pista.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = TextMuted
                                )
                            }
                        } else {
                            LazyColumn(
                                contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 120.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                itemsIndexed(favoriteTracks) { index, track ->
                                    TrackRowItem(
                                        track = track,
                                        isPlayingCurrentTrack = track.id == currentTrackId,
                                        onTrackClick = { onTrackClick(favoriteTracks, index) },
                                        onFavoriteToggle = { onFavoriteToggle(track) },
                                        onAddToPlaylistClick = { onAddToPlaylistClick(track) },
                                        onViewLyricsClick = { onViewLyricsClick(track) }
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Floating Action Button for Create Playlist
            FloatingActionButton(
                onClick = onCreatePlaylistClick,
                containerColor = VibrantOrange,
                contentColor = CharcoalBackground,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(end = 20.dp, bottom = 20.dp)
                    .testTag("fab_create_playlist")
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = "Crear playlist")
            }
        }
    }
}
