package com.save.statussaver2026.navigation

import com.save.statussaver2026.R

sealed class BottomNavItem(
    val route: Any, // Changed from String to Any
    val icon: Int,
    val label: String
) {
    object Home : BottomNavItem(HomeScreen, R.drawable.home, "Home")
    object Saved : BottomNavItem(SavedScreen, R.drawable.saved, "Saved")
    object Setting : BottomNavItem(SettingScreen, R.drawable.settings, "Settings")
}


