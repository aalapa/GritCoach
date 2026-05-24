package com.gritcoach.shared.db.dao

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.gritcoach.shared.db.entities.SessionEventEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SessionEventDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(event: SessionEventEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(events: List<SessionEventEntity>)

    @Query("SELECT * FROM session_events WHERE sessionId = :sessionId ORDER BY timestamp ASC")
    fun getEventsForSession(sessionId: String): Flow<List<SessionEventEntity>>

    @Query("DELETE FROM session_events WHERE sessionId = :sessionId")
    suspend fun deleteForSession(sessionId: String)
}
