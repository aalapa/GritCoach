package com.gritcoach.phone.sync

import android.content.Context
import com.google.android.gms.wearable.PutDataMapRequest
import com.google.android.gms.wearable.Wearable
import com.gritcoach.shared.model.CountDirection
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class WearSyncManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    companion object {
        const val PATH_SETTINGS = "/gritcoach/settings"
        const val KEY_TARGET_SECONDS = "target_seconds"
        const val KEY_DIRECTION = "direction"
        const val KEY_INTERVAL_SECONDS = "interval_seconds"
        const val KEY_MILESTONE_PERCENTS = "milestone_percents"
    }

    suspend fun syncSettings(
        targetSeconds: Int,
        direction: CountDirection,
        intervalSeconds: Int,
        milestonePercents: List<Int>
    ) {
        val request = PutDataMapRequest.create(PATH_SETTINGS).apply {
            dataMap.putInt(KEY_TARGET_SECONDS, targetSeconds)
            dataMap.putString(KEY_DIRECTION, direction.name)
            dataMap.putInt(KEY_INTERVAL_SECONDS, intervalSeconds)
            dataMap.putIntegerArrayList(KEY_MILESTONE_PERCENTS, ArrayList(milestonePercents))
        }.asPutDataRequest().setUrgent()

        Wearable.getDataClient(context).putDataItem(request).await()
    }
}
