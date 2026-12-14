package com.example.booster.ui

import android.text.format.Formatter
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.booster.data.StatsRepository
import com.example.booster.data.SystemStats
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen() {
    val context = LocalContext.current
    val repo = remember { StatsRepository(context) }
    var stats by remember { mutableStateOf(repo.read()) }

    // Refresh every 2 seconds while the screen is visible
    LaunchedEffect(Unit) {
        while (true) {
            stats = repo.read()
            delay(2000)
        }
    }

    Scaffold(topBar = { TopAppBar(title = { Text("Booster") }) }) { padding ->
        Column(
            Modifier.padding(padding).padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StatCard(
                title = "Memory (RAM)",
                progress = stats.ramUsed.toFloat() / stats.ramTotal,
                detail = "${fmt(stats.ramUsed)} / ${fmt(stats.ramTotal)}",
            )
            StatCard(
                title = "Storage",
                progress = stats.storageUsed.toFloat() / stats.storageTotal,
                detail = "${fmt(stats.storageUsed)} / ${fmt(stats.storageTotal)}",
            )
            BatteryCard(stats)
        }
    }
}

@Composable
private fun fmt(bytes: Long): String =
    Formatter.formatFileSize(LocalContext.current, bytes)

@Composable
private fun StatCard(title: String, progress: Float, detail: String) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(detail, style = MaterialTheme.typography.bodyMedium)
        }
    }
}

@Composable
private fun BatteryCard(s: SystemStats) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Battery", style = MaterialTheme.typography.titleMedium)
            LinearProgressIndicator(
                progress = { s.batteryPercent / 100f },
                modifier = Modifier.fillMaxWidth(),
            )
            Text(
                "${s.batteryPercent}%  •  ${"%.1f".format(s.batteryTempC)}°C" +
                    if (s.charging) "  •  Charging" else "",
                style = MaterialTheme.typography.bodyMedium,
            )
        }
    }
}
