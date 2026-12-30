package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "tracks")
data class TrackEntity(
    @PrimaryKey val id: Long,
    val title: String,
    val artist: String,
    val album: String,
    val durationMs: Long,
    val contentUri: String,
    val artUri: String? = null,
    val folderPath: String = "",
    val isFavorite: Boolean = false,
    val playCount: Int = 0,
    val lastPlayedTimestamp: Long = 0L,
    val lyrics: String? = null,
    val genre: String? = "Local Audio",
    val year: Int? = 2024,
    val fileSize: Long = 0L,
    val dateAdded: Long = System.currentTimeMillis()
)
