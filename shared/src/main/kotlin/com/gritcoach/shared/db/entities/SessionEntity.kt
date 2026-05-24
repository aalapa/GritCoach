package com.gritcoach.shared.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.gritcoach.shared.model.SessionMode
import com.gritcoach.shared.model.SessionType

@Entity(tableName = "sessions")
data class SessionEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val type: SessionType,
    val mode: SessionMode,
    val startedAt: Long,
    val endedAt: Long? = null,
    val notes: String? = null
)
