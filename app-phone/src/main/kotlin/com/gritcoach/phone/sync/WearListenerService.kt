package com.gritcoach.phone.sync

import com.google.android.gms.wearable.DataEventBuffer
import com.google.android.gms.wearable.MessageEvent
import com.google.android.gms.wearable.WearableListenerService
import com.gritcoach.shared.model.EventType
import com.gritcoach.shared.model.SessionMode
import com.gritcoach.shared.model.SessionType
import com.gritcoach.shared.repository.SessionRepository
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import javax.inject.Inject

// Receives session data sent back from the watch after a workout
@AndroidEntryPoint
class WearListenerService : WearableListenerService() {

    @Inject lateinit var sessionRepository: SessionRepository
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    companion object {
        const val PATH_SESSION_COMPLETE = "/gritcoach/session/complete"
    }

    override fun onMessageReceived(event: MessageEvent) {
        if (event.path == PATH_SESSION_COMPLETE) {
            // Phase 2: parse session payload and persist to phone DB
            // For now, just log receipt
        }
    }

    override fun onDataChanged(events: DataEventBuffer) {
        // Future: sync data items from watch
        events.release()
    }
}
