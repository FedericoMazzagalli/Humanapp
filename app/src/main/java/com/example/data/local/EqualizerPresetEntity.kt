package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "equalizer_presets")
data class EqualizerPresetEntity(
    @PrimaryKey(autoGenerate = true) val presetId: Long = 0,
    val name: String,
    val bassBoost: Int = 50, // 0 to 100
    val virtualizer: Int = 30, // 0 to 100
    val bandLevels: String = "0,0,0,0,0", // 60Hz, 230Hz, 910Hz, 3.6kHz, 14kHz in dB offset (-10 to +10)
    val isActive: Boolean = false
)
