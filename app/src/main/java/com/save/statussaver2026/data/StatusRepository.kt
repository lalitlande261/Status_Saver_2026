package com.save.statussaver2026.data

import android.content.Context
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import com.save.statussaver2026.model.StatusItem

class StatusRepository(private val context: Context) {

    fun getStatuses(folderUri: Uri): List<StatusItem> {
        val root = DocumentFile.fromTreeUri(context, folderUri) ?: return emptyList()

        return root.listFiles()
            .filter { it.isFile && it.name != null }
            .mapNotNull { file ->
                val name = file.name!!.lowercase()

                when {
                    name.endsWith(".jpg") || name.endsWith(".png") ->
                        StatusItem(uri = file.uri, isVideo = false, lastModified = file.lastModified())

                    name.endsWith(".mp4") ->
                        StatusItem(uri = file.uri, isVideo = true, lastModified = file.lastModified())

                    else -> null
                }
            }
            .sortedByDescending { it.lastModified } // 🔥 Latest first
    }
}