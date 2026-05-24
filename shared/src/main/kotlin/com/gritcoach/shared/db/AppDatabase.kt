package com.gritcoach.shared.db

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.gritcoach.shared.db.dao.AudioTrackDao
import com.gritcoach.shared.db.dao.SessionDao
import com.gritcoach.shared.db.dao.SessionEventDao
import com.gritcoach.shared.db.entities.AudioTrackEntity
import com.gritcoach.shared.db.entities.ExerciseSetEntity
import com.gritcoach.shared.db.entities.SessionEntity
import com.gritcoach.shared.db.entities.SessionEventEntity
import com.gritcoach.shared.db.entities.UserEntity

@Database(
    entities = [
        UserEntity::class,
        SessionEntity::class,
        SessionEventEntity::class,
        ExerciseSetEntity::class,
        AudioTrackEntity::class,
    ],
    version = 1,
    exportSchema = true
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun sessionDao(): SessionDao
    abstract fun sessionEventDao(): SessionEventDao
    abstract fun audioTrackDao(): AudioTrackDao
}
