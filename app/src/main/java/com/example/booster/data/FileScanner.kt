package com.example.booster.data

import android.content.ContentUris
import android.content.Context
import android.net.Uri
import android.provider.MediaStore

data class MediaFile(val uri: Uri, val name: String, val size: Long, val type: String)

data class ScanResult(val large: List<MediaFile>, val duplicates: List<MediaFile>)

object FileScanner {

    private const val LARGE_BYTES = 50L * 1024 * 1024

    fun scan(context: Context): ScanResult {
        val all = mutableListOf<MediaFile>()
        val cols = arrayOf(
            MediaStore.MediaColumns._ID,
            MediaStore.MediaColumns.DISPLAY_NAME,
            MediaStore.MediaColumns.SIZE,
        )
        val sources = listOf(
            "Video" to MediaStore.Video.Media.EXTERNAL_CONTENT_URI,
            "Photo" to MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            "Audio" to MediaStore.Audio.Media.EXTERNAL_CONTENT_URI,
        )
        for ((type, base) in sources) {
            try {
                context.contentResolver.query(base, cols, null, null, null)?.use { c ->
                    val idCol = c.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                    val nameCol = c.getColumnIndexOrThrow(MediaStore.MediaColumns.DISPLAY_NAME)
                    val sizeCol = c.getColumnIndexOrThrow(MediaStore.MediaColumns.SIZE)
                    while (c.moveToNext()) {
                        all += MediaFile(
                            uri = ContentUris.withAppendedId(base, c.getLong(idCol)),
                            name = c.getString(nameCol) ?: "unknown",
                            size = c.getLong(sizeCol),
                            type = type,
                        )
                    }
                }
            } catch (_: Exception) { /* no permission for this collection */ }
        }

        val large = all.filter { it.size >= LARGE_BYTES }.sortedByDescending { it.size }

        // Possible duplicates: same name and same size; keep the first copy, list the rest
        val dupes = all.filter { it.size > 0 }
            .groupBy { it.name to it.size }
            .values.filter { it.size > 1 }
            .flatMap { it.drop(1) }
            .sortedByDescending { it.size }

        return ScanResult(large, dupes)
    }
}
