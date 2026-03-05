package com.save.statussaver2026.viewmodel

import android.app.Application
import android.content.ContentUris
import android.provider.MediaStore
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.save.statussaver2026.model.StatusItem
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class SavedViewModel(application: Application) : AndroidViewModel(application) {
    private val _savedItems = MutableStateFlow<List<StatusItem>>(emptyList())
    val savedItems: StateFlow<List<StatusItem>> = _savedItems.asStateFlow()

    fun loadSavedStatus() {
        viewModelScope.launch(Dispatchers.IO) {
            val resolver = getApplication<Application>().contentResolver
            val newSavedList = mutableListOf<StatusItem>()

            val projection = arrayOf(
                MediaStore.MediaColumns._ID,
                MediaStore.MediaColumns.DATE_MODIFIED,
                MediaStore.MediaColumns.MIME_TYPE,
                MediaStore.MediaColumns.DISPLAY_NAME
            )

            // Look in both Pictures and Movies folders
            val selection = "${MediaStore.MediaColumns.RELATIVE_PATH} LIKE ?"
            val selectionArgs = arrayOf("%StatusSaver%")

            val collections = listOf(
                MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
                MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            )

            collections.forEach { collection ->
                resolver.query(
                    collection,
                    projection,
                    selection,
                    selectionArgs,
                    "${MediaStore.MediaColumns.DATE_MODIFIED} DESC"
                )?.use { cursor ->
                    val idCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID)
                    val mimeCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.MIME_TYPE)
                    val dateCol = cursor.getColumnIndexOrThrow(MediaStore.MediaColumns.DATE_MODIFIED)

                    while (cursor.moveToNext()) {
                        val id = cursor.getLong(idCol)
                        val mime = cursor.getString(mimeCol) ?: ""
                        val date = cursor.getLong(dateCol) * 1000
                        val contentUri = ContentUris.withAppendedId(collection, id)

                        newSavedList.add(
                            StatusItem(
                                uri = contentUri,
                                isVideo = mime.startsWith("video/"),
                                lastModified = date
                            )
                        )
                    }
                }
            }

            val finalSortedList = newSavedList.sortedByDescending { it.lastModified }

            // Only update if the list has actually changed (prevents flickering)
            if (_savedItems.value != finalSortedList) {
                _savedItems.value = finalSortedList
            }
        }
    }

    fun deleteStatus(item: StatusItem) {
        viewModelScope.launch(Dispatchers.IO) {
            try {
                getApplication<Application>().contentResolver.delete(item.uri, null, null)
                loadSavedStatus() // Refresh after delete
            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }
}