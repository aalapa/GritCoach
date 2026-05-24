package com.gritcoach.shared.db.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.gritcoach.shared.db.entities.AudioTrackEntity
import com.gritcoach.shared.model.AudioCategory
import kotlinx.coroutines.flow.Flow

@Dao
interface AudioTrackDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(track: AudioTrackEntity)

    @Update
    suspend fun update(track: AudioTrackEntity)

    @Delete
    suspend fun delete(track: AudioTrackEntity)

    @Query("SELECT * FROM audio_tracks ORDER BY createdAt DESC")
    fun getAllFlow(): Flow<List<AudioTrackEntity>>

    @Query("SELECT * FROM audio_tracks WHERE category = :category ORDER BY createdAt DESC")
    fun getByCategory(category: AudioCategory): Flow<List<AudioTrackEntity>>

    @Query("SELECT * FROM audio_tracks WHERE syncedToWatch = 1")
    fun getSyncedTracks(): Flow<List<AudioTrackEntity>>

    @Query("UPDATE audio_tracks SET syncedToWatch = :synced WHERE id = :id")
    suspend fun updateSyncStatus(id: String, synced: Boolean)
}
