package com.gritcoach.wear.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.gritcoach.shared.model.CountDirection
import com.gritcoach.wear.timer.TimerEngine
import com.gritcoach.wear.timer.TimerState
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import javax.inject.Inject

@HiltViewModel
class TimerViewModel @Inject constructor(
    private val timerEngine: TimerEngine
) : ViewModel() {

    val timerState: StateFlow<TimerState> = timerEngine.state
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), TimerEngine().state.value)

    // Settings — in Phase 2 these come from DataStore/phone sync
    var targetSeconds: Int = 60
    var direction: CountDirection = CountDirection.DOWN
    var intervalSeconds: Int = 10

    fun increaseTarget() { if (!timerState.value.isRunning) targetSeconds = (targetSeconds + 30).coerceAtMost(3600) }
    fun decreaseTarget() { if (!timerState.value.isRunning) targetSeconds = (targetSeconds - 30).coerceAtLeast(30) }
    fun toggleDirection() { if (!timerState.value.isRunning) direction = if (direction == CountDirection.DOWN) CountDirection.UP else CountDirection.DOWN }
}
