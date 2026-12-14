package com.example.booster.ui

import android.Manifest
import android.app.Activity
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.IntentSenderRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import com.example.booster.data.FileScanner
import com.example.booster.data.MediaFile
import com.example.booster.data.ScanResult
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@Composable
fun CleanerScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    var scan by remember { mutableStateOf<ScanResult?>(null) }
    var scanning by remember { mutableStateOf(false) }
    val selected = remember { mutableStateListOf<Uri>() }

    fun runScan() {
        scope.launch {
            scanning = true
            selected.clear()
            scan = withContext(Dispatchers.IO) { FileScanner.scan(context) }
            scanning = false
        }
    }

    val deleteLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.StartIntentSenderForResult()
    ) { r -> if (r.resultCode == Activity.RESULT_OK) runScan() }

    val permLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { runScan() }

    val perms = if (Build.VERSION.SDK_INT >= 33) arrayOf(
        Manifest.permission.READ_MEDIA_IMAGES,
        Manifest.permission.READ_MEDIA_VIDEO,
        Manifest.permission.READ_MEDIA_AUDIO,
    ) else arrayOf(Manifest.permission.READ_EXTERNAL_STORAGE)

    val result = scan
    val all = result?.let { it.large + it.duplicates }.orEmpty()
    val selectedBytes = all.filter { it.uri in selected }.distinctBy { it.uri }.sumOf { it.size }

    Column(modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
        GlitchText("PURGE//STORAGE")

        NeonButton(
            text = if (scanning) "> SCANNING…" else "☢ SCAN FOR JUNK",
            onClick = { permLauncher.launch(perms) },
            enabled = !scanning,
            color = Neon.Cyan,
        )

        if (result == null) {
            Text(
                "// Finds videos, photos and audio over 50 MB and possible duplicates " +
                    "(same name and size). Nothing is deleted without your confirmation.",
                color = Neon.Dim,
                style = MaterialTheme.typography.bodySmall,
            )
        } else if (all.isEmpty()) {
            Text("> NO JUNK DETECTED // STORAGE CLEAN", color = Neon.Green)
        } else {
            LazyColumn(Modifier.weight(1f)) {
                if (result.large.isNotEmpty()) {
                    item { Header("▌LARGE FILES 50MB+") }
                    items(result.large, key = { "L" + it.uri }) { FileRow(it, selected) }
                }
                if (result.duplicates.isNotEmpty()) {
                    item { Header("▌POSSIBLE DUPLICATES") }
                    items(result.duplicates, key = { "D" + it.uri }) { FileRow(it, selected) }
                }
            }
            NeonButton(
                text = "DELETE ${selected.size} // ${fmt(context, selectedBytes)}",
                onClick = {
                    val sender = MediaStore.createDeleteRequest(
                        context.contentResolver, selected.toList()
                    ).intentSender
                    deleteLauncher.launch(IntentSenderRequest.Builder(sender).build())
                },
                enabled = selected.isNotEmpty(),
                color = Neon.Red,
            )
        }
    }
}

@Composable
private fun Header(text: String) {
    Text(
        text,
        color = Neon.Magenta,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(vertical = 8.dp),
    )
}

@Composable
private fun FileRow(f: MediaFile, selected: MutableList<Uri>) {
    val context = LocalContext.current
    val checked = f.uri in selected
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Checkbox(
            checked = checked,
            onCheckedChange = { if (it) selected.add(f.uri) else selected.remove(f.uri) },
            colors = CheckboxDefaults.colors(
                checkedColor = Neon.Magenta,
                uncheckedColor = Neon.Dim,
                checkmarkColor = Neon.Bg,
            ),
        )
        Column(Modifier.weight(1f)) {
            Text(f.name, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(
                "${f.type.uppercase()} // ${fmt(context, f.size)}",
                color = Neon.Dim,
                style = MaterialTheme.typography.bodySmall,
            )
        }
    }
}
