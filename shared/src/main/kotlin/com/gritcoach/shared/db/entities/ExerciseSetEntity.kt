package com.gritcoach.shared.db.entities

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Table exists from V1 — populated in Phase 3 (exercise tracking)
@Entity(
    tableName = "exercise_sets",
    foreignKeys = [ForeignKey(
        entity = SessionEntity::class,
        parentColumns = ["id"],
        childColumns = ["sessionId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("sessionId")]
)
data class ExerciseSetEntity(
    @PrimaryKey val id: String,
    val sessionId: String,
    val exerciseType: String,
    val targetDurationMs: Long,
    val actualDurationMs: Long,
    val reps: Int? = null,
    val sequenceOrder: Int
)
