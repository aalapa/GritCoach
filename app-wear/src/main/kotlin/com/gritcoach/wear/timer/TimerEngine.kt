package com.gritcoach.wear.timer

import com.gritcoach.shared.model.CountDirection
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

data class TimerState(
    val isRunning: Boolean = false,
    val elapsedSeconds: Int = 0,
    val targetSeconds: Int = 0,
    val direction: CountDirection = CountDirection.DOWN,
    val intervalSeconds: Int = 10,
    val milestonePercents: List<Int> = listOf(25, 50, 75, 90),
    val sessionId: String? = null
) {
    val displaySeconds: Int get() = when (direction) {
        CountDirection.DOWN -> (targetSeconds - elapsedSeconds).coerceAtLeast(0)
        CountDirection.UP -> elapsedSeconds
    }

    val progressFraction: Float get() = if (targetSeconds == 0) 0f
        else (elapsedSeconds.toFloat() / targetSeconds).coerceIn(0f, 1f)

    val isComplete: Boolean get() =
        direction == CountDirection.DOWN && elapsedSeconds >= targetSeconds
}

@Singleton
class TimerEngine @Inject constructor() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private var tickJob: Job? = null

    private val _state = MutableStateFlow(TimerState())
    val state: StateFlow<TimerState> = _state.asStateFlow()

    var onTick: ((seconds: Int) -> Unit)? = null
    var onMilestone: ((percent: Int) -> Unit)? = null
    var onComplete: (() -> Unit)? = null

    fun configure(
        targetSeconds: Int,
        direction: CountDirection,
        intervalSeconds: Int,
        milestonePercents: List<Int>
    ) {
        stop()
        _state.value = TimerState(
            targetSeconds = targetSeconds,
            direction = direction,
            intervalSeconds = intervalSeconds,
            milestonePercents = milestonePercents
        )
    }

    fun start(sessionId: String) {
        if (_state.value.isRunning) return
        _state.value = _state.value.copy(isRunning = true, sessionId = sessionId)
        tickJob = scope.launch {
            while (_state.value.isRunning && !_state.value.isComplete) {
                delay(1_000)
                val current = _state.value
                val newElapsed = current.elapsedSeconds + 1
                _state.value = current.copy(elapsedSeconds = newElapsed)

                val s = _state.value
                if (newElapsed % s.intervalSeconds == 0) {
                    onTick?.invoke(s.displaySeconds)
                }
                checkMilestones(s, newElapsed)

                if (s.isComplete) {
                    _state.value = s.copy(isRunning = false)
                    onComplete?.invoke()
                }
            }
        }
    }

    fun pause() {
        tickJob?.cancel()
        _state.value = _state.value.copy(isRunning = false)
    }

    fun resume(sessionId: String) = start(sessionId)

    fun stop() {
        tickJob?.cancel()
        _state.value = TimerState(
            targetSeconds = _state.value.targetSeconds,
            direction = _state.value.direction,
            intervalSeconds = _state.value.intervalSeconds,
            milestonePercents = _state.value.milestonePercents
        )
    }

    private val firedMilestones = mutableSetOf<Int>()

    private fun checkMilestones(state: TimerState, elapsed: Int) {
        if (state.targetSeconds == 0) return
        val percent = ((elapsed.toFloat() / state.targetSeconds) * 100).toInt()
        state.milestonePercents.forEach { milestone ->
            if (percent >= milestone && milestone !in firedMilestones) {
                firedMilestones.add(milestone)
                onMilestone?.invoke(milestone)
            }
        }
    }

    fun resetMilestones() = firedMilestones.clear()
}
