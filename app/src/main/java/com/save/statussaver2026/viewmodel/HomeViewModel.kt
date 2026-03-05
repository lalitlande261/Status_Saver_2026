package com.save.statussaver2026.viewmodel

import android.app.Application
import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.documentfile.provider.DocumentFile
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.save.statussaver2026.data.StatusRepository
import com.save.statussaver2026.ui.home.HomeUiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

class HomeViewModel(
    application: Application,
    private val repository: StatusRepository
) : AndroidViewModel(application) {

    private val context = application.applicationContext
    private val prefs = context.getSharedPreferences("saver_prefs", Context.MODE_PRIVATE)

    private val _uiState = MutableStateFlow(HomeUiState())
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        // Automatically try to load on startup
        loadStatuses()
    }

    fun onFolderPicked(uri: Uri?) {
        if (uri == null) {
            _uiState.update { it.copy(requestPermissionEvent = false) }
            return
        }


        // --- NEW VALIDATION CHECK ---
        if (!isStatusesFolder(uri)) {
            _uiState.update {
                it.copy(
                    isPermissionGranted = false,
                    requestPermissionEvent = false, // Ask again!
                    errorMessage = "Wrong folder selected. Please select the '.statuses' folder."
                )
            }
            return
        }

        try {
            val takeFlags: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION or
                    Intent.FLAG_GRANT_WRITE_URI_PERMISSION

            context.contentResolver.takePersistableUriPermission(uri, takeFlags)
            prefs.edit().putString("folder_uri", uri.toString()).apply()

            _uiState.update { it.copy(requestPermissionEvent = false, errorMessage = null) }
            loadStatuses()
        } catch (e: Exception) {
            showPermissionError("Failed to persist permission.")
        }
    }

    fun loadStatuses() {
        val uriString = prefs.getString("folder_uri", null)
        if (uriString == null || !isPermissionStillValid(uriString)) {
            _uiState.update {
                it.copy(
                    isPermissionGranted = false,
                    requestPermissionEvent = false
                )
            }
            return
        }

        viewModelScope.launch {
            try {
                val folderUri = Uri.parse(uriString)
                val statuses = repository.getStatuses(folderUri)

                _uiState.update {
                    it.copy(
                        img = statuses.filter { item -> !item.isVideo },
                        video = statuses.filter { item -> item.isVideo },
                        isPermissionGranted = true,
                        requestPermissionEvent = false,
                        errorMessage = null
                    )
                }
            } catch (e: Exception) {
                showPermissionError("Unable to read folder. Please re-grant access.")
            }
        }
    }

    private fun isPermissionStillValid(uriString: String): Boolean {
        val uri = Uri.parse(uriString)
        // Check the Android System's internal "Allowed URIs" list
        return context.contentResolver.persistedUriPermissions.any {
            it.uri == uri && it.isReadPermission
        }
    }


    private fun showPermissionError(message: String) {
        _uiState.update {
            it.copy(
                isPermissionGranted = false,
                errorMessage = message
            )
        }
    }

    fun onTabSelected(index: Int) {
        _uiState.update { it.copy(selectedTab = index) }

    }
    private fun isStatusesFolder(uri: Uri): Boolean {
        // Convert URI to a DocumentFile to check the actual display name
        val documentFile = DocumentFile.fromTreeUri(context, uri)
        val folderName = documentFile?.name ?: ""

        // Most devices use ".Statuses" or "Statuses"
        // We also check the path as a fallback
        val path = uri.path ?: ""

        return folderName.equals(".Statuses", ignoreCase = true) ||
                folderName.equals("Statuses", ignoreCase = true) ||
                path.endsWith(".Statuses", ignoreCase = true)
    }
    fun requestFolderPermission() {
        _uiState.update { it.copy(requestPermissionEvent = true) }
    }
    fun onPermissionEventHandled() {
        _uiState.update { it.copy(requestPermissionEvent = false) }
    }

}