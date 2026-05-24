package com.gritcoach.shared.db.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val id: String,
    val displayName: String,
    val avatarUrl: String? = null,
    val createdAt: Long = System.currentTimeMillis()
)
