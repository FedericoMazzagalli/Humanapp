package com.example.data.repository

import android.content.ContentUris
import android.content.Context
import android.provider.MediaStore
import com.example.data.local.EqualizerPresetEntity
import com.example.data.local.MusicDao
import com.example.data.local.PlaylistEntity
import com.example.data.local.PlaylistTrackCrossRef
import com.example.data.local.TrackEntity
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class MusicRepository(
    private val context: Context,
    private val musicDao: MusicDao
) {
    val allTracks: Flow<List<TrackEntity>> = musicDao.getAllTracks()
    val favoriteTracks: Flow<List<TrackEntity>> = musicDao.getFavoriteTracks()
    val mostPlayedTracks: Flow<List<TrackEntity>> = musicDao.getMostPlayedTracks()
    val recentlyPlayedTracks: Flow<List<TrackEntity>> = musicDao.getRecentlyPlayedTracks()
    val allPlaylists: Flow<List<PlaylistEntity>> = musicDao.getAllPlaylists()
    val allPresets: Flow<List<EqualizerPresetEntity>> = musicDao.getAllPresets()

    suspend fun getTrackCount(): Int = musicDao.getTrackCount()

    suspend fun toggleFavorite(trackId: Long, isFavorite: Boolean) {
        musicDao.setFavorite(trackId, isFavorite)
    }

    suspend fun recordTrackPlayback(trackId: Long) {
        musicDao.incrementPlayCount(trackId)
    }

    fun getTracksForPlaylist(playlistId: Long): Flow<List<TrackEntity>> {
        return musicDao.getTracksForPlaylist(playlistId)
    }

    suspend fun createPlaylist(name: String, coverArtUri: String? = null): Long {
        val playlist = PlaylistEntity(name = name, coverArtUri = coverArtUri)
        return musicDao.insertPlaylist(playlist)
    }

    suspend fun addTrackToPlaylist(playlistId: Long, trackId: Long) {
        val nextOrder = (musicDao.getMaxOrderIndexSync(playlistId) ?: -1) + 1
        musicDao.addTrackToPlaylist(PlaylistTrackCrossRef(playlistId, trackId, nextOrder))
    }

    suspend fun removeTrackFromPlaylist(playlistId: Long, trackId: Long) {
        musicDao.removeTrackFromPlaylist(playlistId, trackId)
    }

    suspend fun deletePlaylist(playlistId: Long) {
        musicDao.clearPlaylistTracks(playlistId)
        musicDao.deletePlaylist(playlistId)
    }

    suspend fun saveEqualizerPreset(preset: EqualizerPresetEntity) {
        musicDao.insertPreset(preset)
    }

    suspend fun setActivePreset(presetId: Long) {
        musicDao.setActivePreset(presetId)
    }

    suspend fun updateTrackLyrics(trackId: Long, lyrics: String) {
        val track = musicDao.getTrackByIdSync(trackId)
        if (track != null) {
            musicDao.updateTrack(track.copy(lyrics = lyrics))
        }
    }

    suspend fun scanMediaStoreTracks(): Int = withContext(Dispatchers.IO) {
        val scannedTracks = mutableListOf<TrackEntity>()
        val projection = arrayOf(
            MediaStore.Audio.Media._ID,
            MediaStore.Audio.Media.TITLE,
            MediaStore.Audio.Media.ARTIST,
            MediaStore.Audio.Media.ALBUM,
            MediaStore.Audio.Media.DURATION,
            MediaStore.Audio.Media.DATA,
            MediaStore.Audio.Media.ALBUM_ID,
            MediaStore.Audio.Media.DATE_ADDED
        )

        val selection = "${MediaStore.Audio.Media.IS_MUSIC} != 0"

        try {
            val cursor = context.contentResolver.query(
                MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
                projection,
                selection,
                null,
                "${MediaStore.Audio.Media.TITLE} ASC"
            )

            cursor?.use { c ->
                val idCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media._ID)
                val titleCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.TITLE)
                val artistCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ARTIST)
                val albumCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM)
                val durationCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DURATION)
                val dataCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATA)
                val albumIdCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.ALBUM_ID)
                val dateAddedCol = c.getColumnIndexOrThrow(MediaStore.Audio.Media.DATE_ADDED)

                while (c.moveToNext()) {
                    val id = c.getLong(idCol)
                    val title = c.getString(titleCol) ?: "Pista desconocida"
                    val artist = c.getString(artistCol) ?: "Artista desconocido"
                    val album = c.getString(albumCol) ?: "Álbum desconocido"
                    val duration = c.getLong(durationCol)
                    val data = c.getString(dataCol) ?: ""
                    val albumId = c.getLong(albumIdCol)
                    val dateAdded = c.getLong(dateAddedCol)

                    val contentUri = ContentUris.withAppendedId(
                        MediaStore.Audio.Media.EXTERNAL_CONTENT_URI, id
                    ).toString()

                    val albumArtUri = ContentUris.withAppendedId(
                        android.net.Uri.parse("content://media/external/audio/albumart"), albumId
                    ).toString()

                    val folder = if (data.contains("/")) data.substringBeforeLast("/") else "Música"

                    scannedTracks.add(
                        TrackEntity(
                            id = id,
                            title = title,
                            artist = if (artist == "<unknown>") "Artista local" else artist,
                            album = if (album == "<unknown>") "Álbum local" else album,
                            durationMs = if (duration > 0) duration else 180000L,
                            contentUri = contentUri,
                            artUri = albumArtUri,
                            folderPath = folder,
                            dateAdded = dateAdded
                        )
                    )
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }

        if (scannedTracks.isNotEmpty()) {
            musicDao.insertTracks(scannedTracks)
        }
        return@withContext scannedTracks.size
    }

    suspend fun populateSampleLibraryIfEmpty() = withContext(Dispatchers.IO) {
        val existingIds = musicDao.getAllTrackIdsSync().toSet()
        val allCatalogTracks = getInitialSampleTracks()
        val guidedCatalog = GuidedExperiencesCatalog.getAllGuidedTracks()

        // Insert any missing catalog tracks
        val missingTracks = allCatalogTracks.filter { it.id !in existingIds }
        if (missingTracks.isNotEmpty()) {
            musicDao.insertTracks(missingTracks)
        }

        // Upgrade previously seeded 201..205 tracks if they still have the old generic genre tag
        guidedCatalog.filter { it.id in existingIds }.forEach { updated ->
            val current = musicDao.getTrackByIdSync(updated.id)
            if (current != null && current.genre == "Experiencias Guiadas") {
                musicDao.updateTrack(
                    current.copy(
                        album = updated.album,
                        genre = updated.genre,
                        artUri = updated.artUri,
                        lyrics = updated.lyrics
                    )
                )
            }
        }

        // Seed or update built-in playlists idempotently
        val existingPlaylists = musicDao.getAllPlaylistsSync()
        val playlistByName = existingPlaylists.associateBy { it.name }

        suspend fun ensurePlaylistWithTracks(
            name: String,
            coverArtUri: String?,
            isSmart: Boolean,
            tracks: List<TrackEntity>
        ) {
            val playlistId = playlistByName[name]?.playlistId ?: musicDao.insertPlaylist(
                PlaylistEntity(name = name, coverArtUri = coverArtUri, isSmart = isSmart)
            )
            val existingTrackIds = musicDao.getTrackIdsForPlaylistSync(playlistId).toSet()
            var nextOrder = (musicDao.getMaxOrderIndexSync(playlistId) ?: -1) + 1
            tracks.forEach { track ->
                if (track.id !in existingTrackIds) {
                    musicDao.addTrackToPlaylist(PlaylistTrackCrossRef(playlistId, track.id, nextOrder++))
                }
            }
        }

        val guidedTracks = guidedCatalog
        val juegosDeImagenes = guidedTracks.filter { it.album == "Juegos de Imágenes" }
        val narraciones = guidedTracks.filter { it.album == "Narraciones" }
        val musicTracks = allCatalogTracks.filter { it.id < 200L }

        ensurePlaylistWithTracks(
            name = "Experiencias Guiadas (Silo)",
            coverArtUri = "drawable/img_humanapp_separator",
            isSmart = true,
            tracks = guidedTracks
        )
        ensurePlaylistWithTracks(
            name = "Juegos de Imágenes",
            coverArtUri = "drawable/img_guiadas_separator",
            isSmart = true,
            tracks = juegosDeImagenes
        )
        ensurePlaylistWithTracks(
            name = "Narraciones",
            coverArtUri = "drawable/img_hero_banner",
            isSmart = true,
            tracks = narraciones
        )
        ensurePlaylistWithTracks(
            name = "Favoritas y Destacadas",
            coverArtUri = "drawable/img_playlist_fav",
            isSmart = true,
            tracks = allCatalogTracks.filter { it.isFavorite }
        )
        ensurePlaylistWithTracks(
            name = "Música Ambiental Local",
            coverArtUri = "drawable/img_app_icon",
            isSmart = false,
            tracks = musicTracks
        )

        if (musicDao.getPresetCountSync() == 0) {
            musicDao.insertPreset(EqualizerPresetEntity(name = "Plano", bassBoost = 0, virtualizer = 0, bandLevels = "0,0,0,0,0", isActive = false))
            musicDao.insertPreset(EqualizerPresetEntity(name = "Graves Profundos", bassBoost = 85, virtualizer = 40, bandLevels = "6,4,0,-2,-3", isActive = true))
            musicDao.insertPreset(EqualizerPresetEntity(name = "Voz Clara", bassBoost = 30, virtualizer = 20, bandLevels = "-2,2,6,4,1", isActive = false))
            musicDao.insertPreset(EqualizerPresetEntity(name = "Calidez Acústica", bassBoost = 50, virtualizer = 30, bandLevels = "3,2,1,2,4", isActive = false))
            musicDao.insertPreset(EqualizerPresetEntity(name = "Meditación Suave", bassBoost = 40, virtualizer = 55, bandLevels = "2,1,0,-1,-2", isActive = false))
        }
    }

    private fun getInitialSampleTracks(): List<TrackEntity> {
        val localMusic = listOf(
            TrackEntity(
                id = 101L,
                title = "Horizonte Neón",
                artist = "Ondas Carbón",
                album = "Resonancia Offline",
                durationMs = 204000L,
                contentUri = "synth://101",
                artUri = "drawable/img_playlist_fav",
                folderPath = "/storage/emulated/0/Music/Synthwave",
                isFavorite = true,
                genre = "Synthwave",
                lyrics = """
                    [00:12.00] Conduciendo bajo la lluvia ámbar
                    [00:24.00] Ecos del sonido local en repetición
                    [00:36.00] Sombras de neón en el tablero oscuro
                    [00:48.00] Música sin conexión para siempre
                """.trimIndent(),
                fileSize = 8400000L
            ),
            TrackEntity(
                id = 102L,
                title = "Pulso Nocturno",
                artist = "Pulso Ámbar",
                album = "Frecuencia Profunda Vol. 1",
                durationMs = 186000L,
                contentUri = "synth://102",
                artUri = "drawable/img_hero_banner",
                folderPath = "/storage/emulated/0/Music/Grooves",
                isFavorite = true,
                genre = "Deep House",
                lyrics = """
                    [00:10.00] Siente el ritmo profundo vibrar
                    [00:22.00] Ecualizador ajustado con precisión
                    [00:34.00] Luces naranja vibrante en la oscuridad
                """.trimIndent(),
                fileSize = 7200000L
            ),
            TrackEntity(
                id = 103L,
                title = "Cuerdas al Atardecer",
                artist = "Acústico Sereno",
                album = "Sesiones Acústicas",
                durationMs = 225000L,
                contentUri = "synth://103",
                artUri = "drawable/img_playlist_fav",
                folderPath = "/storage/emulated/0/Music/Acoustic",
                isFavorite = false,
                genre = "Acústico",
                lyrics = """
                    [00:15.00] Cuerdas suaves sobre horizontes dorados
                    [00:30.00] Calidez acústica en la palma de tu mano
                """.trimIndent(),
                fileSize = 9100000L
            ),
            TrackEntity(
                id = 104L,
                title = "Graves Orbitales",
                artist = "Dinámica Sub",
                album = "Teoría de Bajas Frecuencias",
                durationMs = 198000L,
                contentUri = "synth://104",
                artUri = "drawable/img_hero_banner",
                folderPath = "/storage/emulated/0/Music/Bass",
                isFavorite = false,
                genre = "Electrónica / Bass",
                lyrics = """
                    [00:08.00] Frecuencia subgrabe en armonía
                    [00:20.00] Bóveda local sin compresión
                """.trimIndent(),
                fileSize = 8100000L
            ),
            TrackEntity(
                id = 105L,
                title = "Brisa Naranja",
                artist = "Deriva Solar",
                album = "Cintas Ambientales",
                durationMs = 240000L,
                contentUri = "synth://105",
                artUri = "drawable/img_guiadas_separator",
                folderPath = "/storage/emulated/0/Download/Ambient",
                isFavorite = false,
                genre = "Ambiente",
                lyrics = """
                    [00:15.00] Olas suaves sobre arena cálida
                    [00:40.00] Serenidad consciente sin interrupciones
                """.trimIndent(),
                fileSize = 10200000L
            ),
            TrackEntity(
                id = 106L,
                title = "Pausa Lo-Fi",
                artist = "Taller Sonoro",
                album = "Cinta Local #4",
                durationMs = 155000L,
                contentUri = "synth://106",
                artUri = "drawable/img_app_icon",
                folderPath = "/storage/emulated/0/Music/Lofi",
                isFavorite = true,
                genre = "Lo-Fi",
                lyrics = """
                    [00:05.00] Suave textura de vinilo
                    [00:20.00] Enfoque tranquilo en una tarde serena
                """.trimIndent(),
                fileSize = 6100000L
            ),
            TrackEntity(
                id = 107L,
                title = "Catalizador Eléctrico",
                artist = "Circuito Vivo",
                album = "Alta Tensión",
                durationMs = 212000L,
                contentUri = "synth://107",
                artUri = "drawable/img_hero_banner",
                folderPath = "/storage/emulated/0/Music/Rock",
                isFavorite = false,
                genre = "Rock",
                lyrics = """
                    [00:10.00] Guitarras al máximo nivel
                    [00:30.00] Energía imparable sin conexión
                """.trimIndent(),
                fileSize = 8900000L
            )
        )
        return GuidedExperiencesCatalog.getAllGuidedTracks() + localMusic
    }
}
