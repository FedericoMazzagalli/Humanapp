package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "playlists")
data class PlaylistEntity(
    @PrimaryKey(autoGenerate = true) val playlistId: Long = 0,
    val name: String,
    val createdTimestamp: Long = System.currentTimeMillis(),
    val coverArtUri: String? = null,
    val isSmart: Boolean = false
)
