package com.save.statussaver2026.navigation

import kotlinx.serialization.Serializable

@Serializable
data object HomeScreen
@Serializable
data object SavedScreen
@Serializable
data object SettingScreen

@Serializable
data class StatusViewer(val startIndex: Int, val isVideo: Boolean)