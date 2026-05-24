package com.gritcoach.shared.repository

import com.gritcoach.shared.db.dao.SessionDao
import com.gritcoach.shared.db.dao.SessionEventDao
import com.gritcoach.shared.db.entities.SessionEntity
import com.gritcoach.shared.db.entities.SessionEventEntity
import com.gritcoach.shared.model.EventType
import com.gritcoach.shared.model.SessionMode
import com.gritcoach.shared.model.SessionType
import kotlinx.coroutines.flow.Flow
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SessionRepository @Inject constructor(
    private val sessionDao: SessionDao,
    private val eventDao: SessionEventDao
) {
    fun getAllSessions(): Flow<List<SessionEntity>> = sessionDao.getAllFlow()

    suspend fun startSession(userId: String, type: SessionType, mode: SessionMode): String {
        val id = UUID.randomUUID().toString()
        sessionDao.insert(SessionEntity(id = id, userId = userId, type = type, mode = mode, startedAt = System.currentTimeMillis()))
        return id
    }

    suspend fun closeSession(sessionId: String) {
        sessionDao.closeSession(sessionId, System.currentTimeMillis())
    }

    suspend fun logEvent(sessionId: String, eventType: EventType, value: String? = null) {
        eventDao.insert(
            SessionEventEntity(
                id = UUID.randomUUID().toString(),
                sessionId = sessionId,
                timestamp = System.currentTimeMillis(),
                eventType = eventType,
                value = value
            )
        )
    }

    fun getEventsForSession(sessionId: String) = eventDao.getEventsForSession(sessionId)
}
