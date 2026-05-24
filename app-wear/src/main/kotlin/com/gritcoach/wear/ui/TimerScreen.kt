package com.gritcoach.wear.ui

import android.content.Context
import android.content.Intent
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.wear.compose.material.Button
import androidx.wear.compose.material.ButtonDefaults
import androidx.wear.compose.material.CircularProgressIndicator
import androidx.wear.compose.material.MaterialTheme
import androidx.wear.compose.material.Text
import com.gritcoach.shared.model.CountDirection
import com.gritcoach.wear.timer.TimerService

@Composable
fun TimerScreen(viewModel: TimerViewModel) {
    val state by viewModel.timerState.collectAsState()
    val context = LocalContext.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colors.background),
        contentAlignment = Alignment.Center
    ) {
        CircularProgressIndicator(
            progress = state.progressFraction,
            modifier = Modifier.fillMaxSize().padding(4.dp),
            strokeWidth = 6.dp,
            indicatorColor = if (state.direction == CountDirection.DOWN)
                Color(0xFFE53935) else Color(0xFF43A047),
            trackColor = Color.DarkGray
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = if (state.direction == CountDirection.DOWN) "▼ DOWN" else "▲ UP",
                fontSize = 10.sp,
                color = Color.Gray
            )

            Text(
                text = formatDisplay(state.displaySeconds),
                fontSize = 36.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                textAlign = TextAlign.Center
            )

            Spacer(Modifier.height(8.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                if (!state.isRunning) {
                    Button(
                        onClick = { startTimer(context, viewModel) },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFF43A047)),
                        modifier = Modifier.size(44.dp)
                    ) { Text("▶", fontSize = 16.sp) }

                    Button(
                        onClick = { viewModel.toggleDirection() },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color.DarkGray),
                        modifier = Modifier.size(44.dp)
                    ) { Text("⇅", fontSize = 16.sp) }
                } else {
                    Button(
                        onClick = { sendAction(context, TimerService.ACTION_PAUSE) },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFFFB8C00)),
                        modifier = Modifier.size(44.dp)
                    ) { Text("⏸", fontSize = 16.sp) }

                    Button(
                        onClick = { sendAction(context, TimerService.ACTION_STOP) },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color(0xFFE53935)),
                        modifier = Modifier.size(44.dp)
                    ) { Text("⏹", fontSize = 16.sp) }
                }
            }

            if (!state.isRunning && state.elapsedSeconds == 0) {
                Spacer(Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    Button(
                        onClick = { viewModel.decreaseTarget() },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color.DarkGray),
                        modifier = Modifier.size(32.dp)
                    ) { Text("-", fontSize = 14.sp) }

                    Text(
                        text = formatDisplay(viewModel.targetSeconds),
                        fontSize = 12.sp,
                        color = Color.LightGray
                    )

                    Button(
                        onClick = { viewModel.increaseTarget() },
                        colors = ButtonDefaults.buttonColors(backgroundColor = Color.DarkGray),
                        modifier = Modifier.size(32.dp)
                    ) { Text("+", fontSize = 14.sp) }
                }
            }
        }
    }
}

private fun startTimer(context: Context, viewModel: TimerViewModel) {
    val intent = Intent(context, TimerService::class.java).apply {
        action = TimerService.ACTION_START
        putExtra(TimerService.EXTRA_TARGET_SECONDS, viewModel.targetSeconds)
        putExtra(TimerService.EXTRA_DIRECTION, viewModel.direction.name)
        putExtra(TimerService.EXTRA_INTERVAL, viewModel.intervalSeconds)
    }
    context.startForegroundService(intent)
}

private fun sendAction(context: Context, action: String) {
    context.startService(Intent(context, TimerService::class.java).apply { this.action = action })
}

private fun formatDisplay(totalSeconds: Int): String {
    val m = totalSeconds / 60
    val s = totalSeconds % 60
    return "%02d:%02d".format(m, s)
}
