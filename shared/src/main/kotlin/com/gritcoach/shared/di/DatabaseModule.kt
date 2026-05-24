package com.gritcoach.shared.di

import android.content.Context
import androidx.room.Room
import com.gritcoach.shared.db.AppDatabase
import com.gritcoach.shared.db.dao.AudioTrackDao
import com.gritcoach.shared.db.dao.SessionDao
import com.gritcoach.shared.db.dao.SessionEventDao
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object DatabaseModule {

    @Provides
    @Singleton
    fun provideDatabase(@ApplicationContext context: Context): AppDatabase =
        Room.databaseBuilder(context, AppDatabase::class.java, "gritcoach.db")
            .build()

    @Provides fun provideSessionDao(db: AppDatabase): SessionDao = db.sessionDao()
    @Provides fun provideSessionEventDao(db: AppDatabase): SessionEventDao = db.sessionEventDao()
    @Provides fun provideAudioTrackDao(db: AppDatabase): AudioTrackDao = db.audioTrackDao()
}
