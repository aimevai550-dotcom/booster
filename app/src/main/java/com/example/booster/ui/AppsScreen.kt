package com.example.booster.ui

import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.booster.data.AppRepository

@Composable
fun AppsScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val apps = remember { AppRepository.launchableApps(context) }

    fun open(intent: Intent) {
        try { context.startActivity(intent) } catch (_: Exception) {}
    }

    Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
        GlitchText("APPS//${apps.size}")
        Text(
            "// INFO: clear cache or force stop. REMOVE: uninstall.",
            color = Neon.Dim,
            style = MaterialTheme.typography.bodySmall,
        )
        LazyColumn(Modifier.weight(1f)) {
            items(apps, key = { it.pkg }) { app ->
                Row(
                    Modifier.fillMaxWidth().padding(vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text(app.label, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    TextButton(
                        onClick = {
                            open(Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                Uri.fromParts("package", app.pkg, null)))
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = Neon.Cyan),
                    ) { Text("INFO") }
                    TextButton(
                        onClick = {
                            open(Intent(Intent.ACTION_DELETE, Uri.fromParts("package", app.pkg, null)))
                        },
                        colors = ButtonDefaults.textButtonColors(contentColor = Neon.Red),
                    ) { Text("REMOVE") }
                }
                HorizontalDivider(color = Neon.Dim.copy(alpha = 0.3f))
            }
        }
    }
}
