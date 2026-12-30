package com.example.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.local.TrackEntity
import com.example.ui.theme.CharcoalCard
import com.example.ui.theme.CharcoalSurfaceVariant
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.VibrantOrange
import java.util.Locale

@Composable
fun TrackArtworkImage(
    artUri: String?,
    contentDescription: String?,
    modifier: Modifier = Modifier,
    fallbackIconTint: Color = TextMuted,
    fallbackIconSize: Dp = 28.dp
) {
    val drawableRes = when (artUri) {
        "drawable/img_playlist_fav" -> R.drawable.img_playlist_fav
        "drawable/img_hero_banner" -> R.drawable.img_hero_banner
        "drawable/img_app_icon" -> R.drawable.img_app_icon
        "drawable/img_humanapp_separator" -> R.drawable.img_humanapp_separator
        "drawable/img_guiadas_separator" -> R.drawable.img_guiadas_separator
        else -> null
    }

    if (drawableRes != null) {
        Image(
            painter = painterResource(id = drawableRes),
            contentDescription = contentDescription,
            contentScale = ContentScale.Crop,
            modifier = modifier.fillMaxSize()
        )
    } else {
        Icon(
            imageVector = Icons.Default.MusicNote,
            contentDescription = contentDescription,
            tint = fallbackIconTint,
            modifier = Modifier.size(fallbackIconSize)
        )
    }
}

@Composable
fun TrackRowItem(
    track: TrackEntity,
    isPlayingCurrentTrack: Boolean,
    onTrackClick: () -> Unit,
    onFavoriteToggle: () -> Unit,
    onAddToPlaylistClick: () -> Unit,
    onViewLyricsClick: () -> Unit,
    modifier: Modifier = Modifier,
    onRemoveFromPlaylistClick: (() -> Unit)? = null
) {
    var showMenu by remember { mutableStateOf(false) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(if (isPlayingCurrentTrack) CharcoalSurfaceVariant else CharcoalCard)
            .clickable { onTrackClick() }
            .padding(start = 12.dp, end = 4.dp, top = 8.dp, bottom = 8.dp)
            .testTag("track_row_${track.id}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Track Artwork
        Box(
            modifier = Modifier
                .size(52.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(CharcoalSurfaceVariant),
            contentAlignment = Alignment.Center
        ) {
            TrackArtworkImage(
                artUri = track.artUri,
                contentDescription = "Portada de ${track.title}",
                fallbackIconTint = if (isPlayingCurrentTrack) VibrantOrange else TextMuted,
                fallbackIconSize = 26.dp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Title and Artist
        Column(
            modifier = Modifier.weight(1f)
        ) {
            Text(
                text = track.title,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = if (isPlayingCurrentTrack) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 15.sp
                ),
                color = if (isPlayingCurrentTrack) VibrantOrange else MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "${track.artist} • ${track.album}",
                style = MaterialTheme.typography.bodyMedium.copy(fontSize = 13.sp),
                color = TextSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        // Favorite Toggle Button (48.dp touch target preserved)
        IconButton(
            onClick = onFavoriteToggle,
            modifier = Modifier.testTag("fav_button_${track.id}")
        ) {
            Icon(
                imageVector = if (track.isFavorite) Icons.Default.Favorite else Icons.Outlined.FavoriteBorder,
                contentDescription = if (track.isFavorite) "Quitar de favoritas" else "Marcar como favorita",
                tint = if (track.isFavorite) VibrantOrange else TextMuted,
                modifier = Modifier.size(20.dp)
            )
        }

        // Duration text
        Text(
            text = formatDuration(track.durationMs),
            style = MaterialTheme.typography.bodySmall.copy(fontSize = 12.sp),
            color = TextMuted
        )

        // Dropdown Menu (48.dp touch target preserved)
        Box {
            IconButton(
                onClick = { showMenu = true },
                modifier = Modifier.testTag("menu_button_${track.id}")
            ) {
                Icon(
                    imageVector = Icons.Default.MoreVert,
                    contentDescription = "Más opciones",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
            }

            DropdownMenu(
                expanded = showMenu,
                onDismissRequest = { showMenu = false },
                modifier = Modifier.background(CharcoalSurfaceVariant)
            ) {
                DropdownMenuItem(
                    text = { Text("Agregar a Playlist", color = MaterialTheme.colorScheme.onSurface) },
                    onClick = {
                        showMenu = false
                        onAddToPlaylistClick()
                    }
                )
                DropdownMenuItem(
                    text = { Text("Ver / Editar Guion", color = MaterialTheme.colorScheme.onSurface) },
                    onClick = {
                        showMenu = false
                        onViewLyricsClick()
                    }
                )
                if (onRemoveFromPlaylistClick != null) {
                    DropdownMenuItem(
                        text = { Text("Quitar de esta playlist", color = VibrantOrange) },
                        onClick = {
                            showMenu = false
                            onRemoveFromPlaylistClick()
                        }
                    )
                }
            }
        }
    }
}

fun formatDuration(ms: Long): String {
    val totalSeconds = (ms / 1000).coerceAtLeast(0L)
    val minutes = totalSeconds / 60
    val seconds = totalSeconds % 60
    return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds)
}
