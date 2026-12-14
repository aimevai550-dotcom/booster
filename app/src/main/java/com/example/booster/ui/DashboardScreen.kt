package com.example.booster.ui

import android.content.Context
import android.text.format.Formatter
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import com.example.booster.data.AppRepository
import com.example.booster.data.StatsRepository
import com.example.booster.data.SystemStats
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

fun fmt(ctx: Context, bytes: Long): String = Formatter.formatFileSize(ctx, bytes)

@Composable
fun DashboardScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val repo = remember { StatsRepository(context) }
    var stats by remember { mutableStateOf(repo.read()) }
    var boosting by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(Unit) {
        while (true) {
            stats = repo.read()
            delay(2000)
        }
    }

    Column(
        modifier.padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
        GlitchText("BOOSTER//CRACKED")
        Text(
            "> SYSTEM ONLINE // GLITCH PROTOCOL ACTIVE",
            color = Neon.Green,
            style = MaterialTheme.typography.bodySmall,
        )

        StatCard(
            "[ RAM ]", stats.ramUsed.toFloat() / stats.ramTotal,
            "${fmt(context, stats.ramUsed)} / ${fmt(context, stats.ramTotal)}", Neon.Cyan,
        )
        StatCard(
            "[ STORAGE ]", stats.storageUsed.toFloat() / stats.storageTotal,
            "${fmt(context, stats.storageUsed)} / ${fmt(context, stats.storageTotal)}", Neon.Magenta,
        )
        StatCard(
            "[ POWER CELL ]", stats.batteryPercent / 100f,
            "${stats.batteryPercent}%  //  ${"%.1f".format(stats.batteryTempC)}°C" +
                if (stats.charging) "  //  ⚡ CHARGING" else "",
            Neon.Green,
        )

        NeonButton(
            text = if (boosting) "> INJECTING…" else "⚡ BOOST NOW",
            enabled = !boosting,
            color = Neon.Magenta,
            onClick = {
                scope.launch {
                    boosting = true
                    result = null
                    val before = repo.read().ramUsed
                    withContext(Dispatchers.IO) {
                        AppRepository.killBackground(context)
                        context.cacheDir.listFiles()?.forEach { it.deleteRecursively() }
                    }
                    delay(1500)
                    val after = repo.read()
                    stats = after
                    val freed = before - after.ramUsed
                    result = if (freed > 1024 * 1024)
                        "PURGE COMPLETE // ${fmt(context, freed)} reclaimed"
                    else
                        "SYSTEM ALREADY OPTIMAL // nothing to free"
                    boosting = false
                }
            },
        )

        result?.let {
            Text("> $it", color = Neon.Green, style = MaterialTheme.typography.titleMedium)
        }

        Text(
            "// Boost asks Android to close background apps and clears this app's cache. " +
                "Android manages memory itself and may restart some apps, so gains are temporary. " +
                "Use PURGE to free storage.",
            color = Neon.Dim,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun StatCard(title: String, progress: Float, detail: String, accent: Color) {
    NeonCard(accent = accent) {
        Text(title, color = accent, style = MaterialTheme.typography.titleMedium)
        SegBar(progress, accent)
        Text(detail, style = MaterialTheme.typography.bodyMedium)
    }
}
