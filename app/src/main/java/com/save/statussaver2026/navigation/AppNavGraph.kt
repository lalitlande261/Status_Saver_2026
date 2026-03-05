package com.save.statussaver2026.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.save.statussaver2026.ui.home.HomeRoute
import com.save.statussaver2026.ui.savedStatus.SavedScreen
import com.save.statussaver2026.ui.setting.SettingsScreen
import com.save.statussaver2026.ui.viewer.StatusViewerUi
import com.save.statussaver2026.viewmodel.HomeViewModel


@Composable
fun AppNavGraph(navController: NavHostController) {

    NavHost(
        navController = navController,
        startDestination = HomeScreen
    ) {

        composable<HomeScreen> {
            HomeRoute(
                onStatusClick = { index, isVideo ->
                    navController.navigate(
                        StatusViewer(startIndex = index, isVideo = isVideo)
                    )
                }
            )
        }

        composable<SavedScreen> {
            SavedScreen(navController = navController)
        }

        composable<SettingScreen> {
            SettingsScreen()
        }

        composable<StatusViewer> { backStackEntry ->

            val args = backStackEntry.toRoute<StatusViewer>()

            val homeEntry = remember(backStackEntry) {
                runCatching {
                    navController.getBackStackEntry<HomeScreen>()
                }.getOrNull()
            }

            val viewModel: HomeViewModel =
                homeEntry?.let { viewModel(it) } ?: viewModel()

            val state by viewModel.uiState.collectAsState()

            val items = if (args.isVideo) state.video else state.img

            if (items.isEmpty()) {
                navController.navigateUp()
                return@composable
            }

            StatusViewerUi(
                items = items,
                startIndex = args.startIndex,
                onBack = { navController.navigateUp() }
            )
        }
    }
}


