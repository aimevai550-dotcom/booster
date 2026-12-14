package com.example.booster.ui

import android.content.Intent
import android.provider.Settings
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CutCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp

@Composable
fun ToolsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current

    fun open(action: String) {
        try { context.startActivity(Intent(action)) } catch (_: Exception) {}
    }

    Column(
        modifier.padding(16.dp).verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        GlitchText("TOOLS//KIT")

        ToolButton("BATTERY OPTIMIZATION") { open(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS) }
        ToolButton("BATTERY SAVER") { open(Settings.ACTION_BATTERY_SAVER_SETTINGS) }
        ToolButton("STORAGE SETTINGS") { open(Settings.ACTION_INTERNAL_STORAGE_SETTINGS) }
        ToolButton("MANAGE ALL APPS") { open(Settings.ACTION_APPLICATION_SETTINGS) }
        ToolButton("DISPLAY // REFRESH RATE") { open(Settings.ACTION_DISPLAY_SETTINGS) }
        ToolButton("DEVELOPER OPTIONS") { open(Settings.ACTION_APPLICATION_DEVELOPMENT_SETTINGS) }

        Text(
            "// SPEED HACK: in Developer options set Window, Transition and Animator " +
                "animation scale to 0.5x. The phone feels snappier. If Developer options " +
                "is hidden, tap Build number 7 times in About phone.",
            color = Neon.Green,
            style = MaterialTheme.typography.bodySmall,
        )
    }
}

@Composable
private fun ToolButton(label: String, onClick: () -> Unit) {
    OutlinedButton(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(48.dp),
        shape = CutCornerShape(topEnd = 12.dp, bottomStart = 12.dp),
        border = BorderStroke(1.dp, Neon.Cyan),
        colors = ButtonDefaults.outlinedButtonColors(contentColor = Neon.Cyan),
    ) { Text(label) }
}
