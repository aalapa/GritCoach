package com.gritcoach.phone.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gritcoach.phone.sync.WearSyncManager
import com.gritcoach.shared.model.CountDirection
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TimerSettings(
    val targetSeconds: Int = 60,
    val direction: CountDirection = CountDirection.DOWN,
    val intervalSeconds: Int = 10,
    val milestonePercents: List<Int> = listOf(25, 50, 75, 90),
    val isSyncing: Boolean = false,
    val lastSyncSuccess: Boolean? = null
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val wearSyncManager: WearSyncManager
) : ViewModel() {

    private val _settings = MutableStateFlow(TimerSettings())
    val settings: StateFlow<TimerSettings> = _settings.asStateFlow()

    fun setTargetMinutes(minutes: Int) {
        _settings.update { it.copy(targetSeconds = minutes * 60) }
    }

    fun setDirection(direction: CountDirection) {
        _settings.update { it.copy(direction = direction) }
    }

    fun setInterval(seconds: Int) {
        _settings.update { it.copy(intervalSeconds = seconds) }
    }

    fun toggleMilestone(percent: Int) {
        _settings.update { current ->
            val updated = if (percent in current.milestonePercents)
                current.milestonePercents - percent
            else
                (current.milestonePercents + percent).sorted()
            current.copy(milestonePercents = updated)
        }
    }

    fun syncToWatch() {
        val s = _settings.value
        _settings.update { it.copy(isSyncing = true, lastSyncSuccess = null) }
        viewModelScope.launch {
            runCatching {
                wearSyncManager.syncSettings(s.targetSeconds, s.direction, s.intervalSeconds, s.milestonePercents)
            }.onSuccess {
                _settings.update { it.copy(isSyncing = false, lastSyncSuccess = true) }
            }.onFailure {
                _settings.update { it.copy(isSyncing = false, lastSyncSuccess = false) }
            }
        }
    }
}
