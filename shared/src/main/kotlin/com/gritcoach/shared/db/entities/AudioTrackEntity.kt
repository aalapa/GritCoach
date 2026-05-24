package com.gritcoach.shared.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gritcoach.shared.model.AudioCategory

@Entity(tableName = "audio_tracks")
data class AudioTrackEntity(
    @PrimaryKey val id: String,
    val name: String,
    val category: AudioCategory,
    val filePath: String,
    val durationMs: Long,
    val createdAt: Long = System.currentTimeMillis(),
    val syncedToWatch: Boolean = false
)
