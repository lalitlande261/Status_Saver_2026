package com.save.statussaver2026.ui.home

import android.app.Application
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel
import com.save.statussaver2026.data.StatusRepository
import com.save.statussaver2026.model.StatusItem
import com.save.statussaver2026.viewmodel.HomeViewModel
import com.save.statussaver2026.vmFactory.HomeViewModelFactory

@Composable
fun HomeRoute(
    onStatusClick: (Int, Boolean) -> Unit
) {
    val context = LocalContext.current
    val application = context.applicationContext as Application

    val viewModel: HomeViewModel = viewModel(
        factory = HomeViewModelFactory(
            application,
            StatusRepository(context)
        )
    )

    val state by viewModel.uiState.collectAsState()

    HomeScreenUi(
        state = state,
        onTabSelected = viewModel::onTabSelected,
        onGrantPermission = viewModel::onFolderPicked,
        onRefresh = viewModel::loadStatuses,

        onStatusClick = { list, index ->
            onStatusClick(index, state.selectedTab == 1)
        },
        onManualRequest = viewModel::requestFolderPermission,
        onPermissionHandled = viewModel::onPermissionEventHandled
    )
}