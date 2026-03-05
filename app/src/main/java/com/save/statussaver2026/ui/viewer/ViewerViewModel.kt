package com.save.statussaver2026.ui.viewer

import android.content.ContentValues
import android.content.Context
import android.os.Environment
import android.provider.MediaStore
import android.widget.Toast
import androidx.lifecycle.ViewModel
import com.save.statussaver2026.model.StatusItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class ViewerViewModel(
    startIndex:Int
): ViewModel() {

    private val _currentIndex = MutableStateFlow(startIndex)
    val currentIndex: StateFlow<Int> = _currentIndex

    fun onPageChanged(index:Int){
        _currentIndex.value = index

    }
    fun downloadCurrentStatus(){
        val index = _currentIndex.value
        print("Status download")
    }

    fun shareCurrentStatus(){
        val index = _currentIndex.value
        print("Share status")
    }

    fun saveToGallery(context: Context, item: StatusItem) {
        val resolver = context.contentResolver
        val fileName = "Status_${System.currentTimeMillis()}.${if (item.isVideo) "mp4" else "jpg"}"

        // Create the destination metadata
        val contentValues = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, if (item.isVideo) "video/mp4" else "image/jpeg")
            put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/StatusSaver")
        }
fun saveToGallery(context: Context, item: StatusItem) {
    val resolver = context.contentResolver
    val fileName = "Status_${System.currentTimeMillis()}.${if (item.isVideo) "mp4" else "jpg"}"

    // Create the destination metadata
    val contentValues = ContentValues().apply {
        put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
        put(MediaStore.MediaColumns.MIME_TYPE, if (item.isVideo) "video/mp4" else "image/jpeg")
        put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_PICTURES + "/StatusSaver")
    }

    val uri = resolver.insert(
        if (item.isVideo) MediaStore.Video.Media.EXTERNAL_CONTENT_URI
        else MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
        contentValues
    )

    uri?.let { destUri ->
        resolver.openInputStream(item.uri)?.use { input ->
            resolver.openOutputStream(destUri)?.use { output ->
                input.copyTo(output)
            }
        }
        Toast.makeText(context, "Saved to Gallery!", Toast.LENGTH_SHORT).show()
    }
}
        val uri = resolver.insert(
            if (item.isVideo) MediaStore.Video.Media.EXTERNAL_CONTENT_URI
            else MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            contentValues
        )

        uri?.let { destUri ->
            resolver.openInputStream(item.uri)?.use { input ->
                resolver.openOutputStream(destUri)?.use { output ->
                    input.copyTo(output)
                }
            }
            Toast.makeText(context, "Saved to Gallery!", Toast.LENGTH_SHORT).show()
        }
    }


}