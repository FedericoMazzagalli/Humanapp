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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Storage
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.TrackEntity
import com.example.ui.components.TrackRowItem
import com.example.ui.theme.CharcoalBackground
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalSurfaceVariant
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VibrantOrange

@Composable
fun FoldersScreen(
    allTracks: List<TrackEntity>,
    selectedFolder: String?,
    onFolderSelect: (String?) -> Unit,
    currentTrackId: Long?,
    onTrackClick: (List<TrackEntity>, Int) -> Unit,
    onFavoriteToggle: (TrackEntity) -> Unit,
    onScanStorageClick: () -> Unit,
    onAddToPlaylistClick: (TrackEntity) -> Unit,
    onViewLyricsClick: (TrackEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val foldersMap = allTracks.groupBy { it.folderPath.ifBlank { "/storage/emulated/0/Music" } }

    BackHandler(enabled = selectedFolder != null) {
        onFolderSelect(null)
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(CharcoalBackground)
            .padding(horizontal = 20.dp)
            .testTag("folders_screen"),
        contentPadding = PaddingValues(bottom = 120.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Carpetas Locales",
                        style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Explora el audio por ruta de directorio",
                        style = MaterialTheme.typography.bodySmall,
                        color = VibrantOrange
                    )
                }

                IconButton(onClick = onScanStorageClick) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = "Volver a escanear almacenamiento",
                        tint = VibrantOrange
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Storage Overview Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp)),
                colors = CardDefaults.cardColors(containerColor = CharcoalCard)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(CharcoalSurfaceVariant),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Storage,
                            contentDescription = null,
                            tint = VibrantOrange,
                            modifier = Modifier.size(26.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(14.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${allTracks.size} archivos de audio",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "${foldersMap.keys.size} directorios indexados",
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))
        }

        if (selectedFolder != null) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Button(
                        onClick = { onFolderSelect(null) },
                        colors = ButtonDefaults.buttonColors(containerColor = CharcoalSurfaceVariant)
                    ) {
                        Text("← Todas las carpetas", color = VibrantOrange)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Carpeta: $selectedFolder",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(12.dp))
            }

            val folderTracks = foldersMap[selectedFolder] ?: emptyList()
            items(folderTracks) { track ->
                val idx = folderTracks.indexOf(track)
                TrackRowItem(
                    track = track,
                    isPlayingCurrentTrack = track.id == currentTrackId,
                    onTrackClick = { onTrackClick(folderTracks, idx) },
                    onFavoriteToggle = { onFavoriteToggle(track) },
                    onAddToPlaylistClick = { onAddToPlaylistClick(track) },
                    onViewLyricsClick = { onViewLyricsClick(track) },
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }
        } else {
            item {
                Text(
                    text = "Directorios",
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = MaterialTheme.colorScheme.onSurface,
                    modifier = Modifier.padding(bottom = 12.dp)
                )
            }

            items(foldersMap.keys.toList()) { folderPath ->
                val tracksInFolder = foldersMap[folderPath] ?: emptyList()
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 4.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { onFolderSelect(folderPath) },
                    colors = CardDefaults.cardColors(containerColor = CharcoalCard)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(CharcoalSurfaceVariant),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.FolderOpen,
                                contentDescription = null,
                                tint = VibrantOrange,
                                modifier = Modifier.size(24.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(14.dp))

                        Column(modifier = Modifier.weight(1f)) {
                            val folderName = if (folderPath.contains("/")) folderPath.substringAfterLast("/") else folderPath
                            Text(
                                text = folderName,
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "$folderPath • ${tracksInFolder.size} pistas",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        IconButton(
                            onClick = {
                                if (tracksInFolder.isNotEmpty()) onTrackClick(tracksInFolder, 0)
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Reproducir carpeta",
                                tint = VibrantOrange
                            )
                        }
                    }
                }
            }
        }
    }
}
