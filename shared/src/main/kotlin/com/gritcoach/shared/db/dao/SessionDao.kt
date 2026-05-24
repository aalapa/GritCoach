package com.gritcoach.shared.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gritcoach.shared.db.entities.SessionEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: SessionEntity)

    @Update
    suspend fun update(session: SessionEntity)

    @Query("SELECT * FROM sessions WHERE id = :id")
    suspend fun getById(id: String): SessionEntity?

    @Query("SELECT * FROM sessions ORDER BY startedAt DESC")
    fun getAllFlow(): Flow<List<SessionEntity>>

    @Query("SELECT * FROM sessions WHERE startedAt >= :fromMs ORDER BY startedAt DESC")
    fun getSessionsSince(fromMs: Long): Flow<List<SessionEntity>>

    @Query("UPDATE sessions SET endedAt = :endedAt WHERE id = :id")
    suspend fun closeSession(id: String, endedAt: Long)
}
