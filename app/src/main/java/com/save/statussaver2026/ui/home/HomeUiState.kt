package com.save.statussaver2026.ui.home

import com.save.statussaver2026.model.StatusItem

data class HomeUiState(
    val img: List<StatusItem> = emptyList(),
    val video: List<StatusItem> = emptyList(),

    val selectedTab: Int = 0,

    // Permission
    val isPermissionGranted: Boolean = false,

    // One-time UI events
    val requestPermissionEvent: Boolean = false,

    // UI states
    val isLoading: Boolean = false,
    val errorMessage: String? = null
)