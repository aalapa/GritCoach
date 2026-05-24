package com.gritcoach.phone.ui

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.gritcoach.shared.model.CountDirection

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel) {
    val settings by viewModel.settings.collectAsState()

    Scaffold(
        topBar = { TopAppBar(title = { Text("GritCoach Settings") }) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Spacer(Modifier.height(8.dp))

            // Timer duration
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    val minutes = settings.targetSeconds / 60
                    Text("Timer Duration: $minutes min", style = MaterialTheme.typography.titleMedium)
                    Slider(
                        value = minutes.toFloat(),
                        onValueChange = { viewModel.setTargetMinutes(it.toInt()) },
                        valueRange = 1f..60f,
                        steps = 58
                    )
                }
            }

            // Count direction
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Count Direction", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                        CountDirection.entries.forEachIndexed { index, dir ->
                            SegmentedButton(
                                selected = settings.direction == dir,
                                onClick = { viewModel.setDirection(dir) },
                                shape = SegmentedButtonDefaults.itemShape(index, CountDirection.entries.size)
                            ) { Text(dir.name) }
                        }
                    }
                }
            }

            // Announce interval
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Announce Every: ${settings.intervalSeconds}s", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(1, 5, 10, 30, 60).forEach { sec ->
                            FilterChip(
                                selected = settings.intervalSeconds == sec,
                                onClick = { viewModel.setInterval(sec) },
                                label = { Text("${sec}s") }
                            )
                        }
                    }
                }
            }

            // Milestones
            Card(modifier = Modifier.fillMaxWidth()) {
                Column(Modifier.padding(16.dp)) {
                    Text("Motivation at", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(25, 50, 75, 90).forEach { pct ->
                            FilterChip(
                                selected = pct in settings.milestonePercents,
                                onClick = { viewModel.toggleMilestone(pct) },
                                label = { Text("$pct%") }
                            )
                        }
                    }
                }
            }

            // Sync button
            Button(
                onClick = { viewModel.syncToWatch() },
                modifier = Modifier.fillMaxWidth(),
                enabled = !settings.isSyncing
            ) {
                if (settings.isSyncing) {
                    CircularProgressIndicator(modifier = Modifier.padding(end = 8.dp), strokeWidth = 2.dp)
                }
                Text("Sync to Watch")
            }

            settings.lastSyncSuccess?.let { success ->
                Text(
                    text = if (success) "Synced successfully" else "Sync failed — is your watch connected?",
                    color = if (success) Color(0xFF43A047) else MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}
