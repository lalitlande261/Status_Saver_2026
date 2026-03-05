package com.save.statussaver2026.utils

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.provider.MediaStore
import android.widget.Toast
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

fun downloadStatus(context: Context, uri: Uri, isVideo: Boolean) {
    val resolver = context.contentResolver

    // 1. Create a CLEAN, REPEATABLE filename
    // We take the last 32 characters of the ID to keep the name safe but unique
    val rawId = uri.lastPathSegment?.replace(":", "_") ?: System.currentTimeMillis().toString()
    val uniqueId = if (rawId.length > 32) rawId.takeLast(32) else rawId
    val extension = if (isVideo) "mp4" else "jpg"
    val fileName = "${if (isVideo) "VID" else "IMG"}_$uniqueId.$extension"

    val collection = if (isVideo) MediaStore.Video.Media.EXTERNAL_CONTENT_URI else MediaStore.Images.Media.EXTERNAL_CONTENT_URI
    val folderPath = if (isVideo) "Movies/StatusSaver" else "Pictures/StatusSaver"

    CoroutineScope(Dispatchers.IO).launch {
        try {
            // 2. THE CHECK: Query MediaStore for this exact filename
            val projection = arrayOf(MediaStore.MediaColumns._ID)
            val selection = "${MediaStore.MediaColumns.DISPLAY_NAME} = ?"
            val selectionArgs = arrayOf(fileName)

            var alreadyExists = false
            resolver.query(collection, projection, selection, selectionArgs, null)?.use { cursor ->
                if (cursor.count > 0) alreadyExists = true
            }

            if (alreadyExists) {
                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Already saved! ✔", Toast.LENGTH_SHORT).show()
                }
                return@launch
            }

            // 3. PREPARE THE SAVE
            val contentValues = ContentValues().apply {
                put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
                put(MediaStore.MediaColumns.MIME_TYPE, if (isVideo) "video/mp4" else "image/jpeg")
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    put(MediaStore.MediaColumns.RELATIVE_PATH, folderPath)
                    put(MediaStore.MediaColumns.IS_PENDING, 1)
                }
            }

            val targetUri = resolver.insert(collection, contentValues)

            targetUri?.let { destUri ->
                resolver.openInputStream(uri)?.use { input ->
                    resolver.openOutputStream(destUri)?.use { output ->
                        input.copyTo(output) // Physical copy
                    }
                }

                // 4. THE REVEAL: Finalize the file
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    contentValues.clear()
                    contentValues.put(MediaStore.MediaColumns.IS_PENDING, 0)
                    resolver.update(destUri, contentValues, null, null)
                }

                withContext(Dispatchers.Main) {
                    Toast.makeText(context, "Saved Successfully!", Toast.LENGTH_SHORT).show()
                }
            }
        } catch (e: Exception) {
            e.printStackTrace()
        }
    }
}