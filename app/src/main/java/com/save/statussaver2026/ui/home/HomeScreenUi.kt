package com.save.statussaver2026.ui.home

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.save.statussaver2026.model.StatusItem
import com.save.statussaver2026.ui.root.BottomBarState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreenUi(
    state: HomeUiState,
    onTabSelected: (Int) -> Unit,
    onGrantPermission: (Uri?) -> Unit,
    onRefresh: () -> Unit,
    onStatusClick: (List<StatusItem>, Int) -> Unit,
    onManualRequest: () -> Unit,
    onPermissionHandled: () -> Unit
) {
    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { uri -> onGrantPermission(uri) }

    // 1. Setup Pager State (0 for Images, 1 for Videos)
    val pagerState = rememberPagerState(pageCount = { 2 })
    val coroutineScope = rememberCoroutineScope()

    // 2. Sync Pager with ViewModel (When user swipes)
    LaunchedEffect(pagerState) {
        snapshotFlow { pagerState.currentPage }
            .collect { onTabSelected(it) }
    }
    // 3. Sync ViewModel with Pager (When user clicks Tab)
    LaunchedEffect(state.selectedTab) {
        if (pagerState.currentPage != state.selectedTab) {
            pagerState.animateScrollToPage(state.selectedTab)
        }
    }

    // 4. Auto-Refresh on App Open
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) { onRefresh() }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }
    LaunchedEffect(state.requestPermissionEvent) {
        if (state.requestPermissionEvent && !state.isPermissionGranted) {
            folderPickerLauncher.launch(null)
            onPermissionHandled()
        }
    }



    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Status Saver 2026") },
                actions = {
                    if (state.isPermissionGranted) {
                        IconButton(onClick = onRefresh) {
                            Icon(imageVector = Icons.Default.Refresh, contentDescription = "Refresh")
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .padding(innerPadding)
                .fillMaxSize()
        ) {
            if (!state.isPermissionGranted) {
                PermissionRequestScreen(
                    state = state,
                    onGrantClick = { onManualRequest() }
                )
            } else {
                // ✅ Modern TabRow synced with Pager
                StatusTabRow(
                    selectedTab = state.selectedTab,
                    onTabSelected = { index ->
                        // Update state and trigger pager animation
                        onTabSelected(index)
                    }
                )

                // ✅ HorizontalPager for swiping between tabs
                HorizontalPager(
                    state = pagerState,
                    modifier = Modifier.fillMaxSize(),
                    verticalAlignment = Alignment.Top
                ) { pageIndex ->

                    val currentList = if (pageIndex == 0) state.img else state.video

                    if (currentList.isEmpty()) {
                        EmptyStatusScreen()
                    } else {
                        StatusGrid(
                            items = currentList,
                            onItemClick = { list, index ->
                                onStatusClick(list, index)
                            }
                        )
                    }
                }
            }
        }
    }
}



        // ... Rest of your UI code is the same




/* ------------------------------
   Empty Screen
-------------------------------- */

@Composable
fun EmptyStatusScreen() {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text("No statuses found. View some on WhatsApp first!")
    }
}

/* ------------------------------
   Permission Screen
-------------------------------- */

@Composable
fun PermissionRequestScreen(
    state: HomeUiState,
    onGrantClick: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        if (state.errorMessage != null) {
            Surface(
                color = MaterialTheme.colorScheme.errorContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.padding(bottom = 20.dp)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.Warning, // Standard icon is safer than Resource
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.error
                    )
                    Spacer(Modifier.width(12.dp))
                    Text(
                        text = state.errorMessage,
                        color = MaterialTheme.colorScheme.onErrorContainer,
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        }

        Text(
            text = if (state.errorMessage != null) "Wrong Folder!" else "Setup Required",
            style = MaterialTheme.typography.headlineSmall,
            color = if (state.errorMessage != null) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Updated instructions to be extremely clear
        Card(
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(Modifier.padding(16.dp)) {
                Text("To see statuses, follow these steps:", style = MaterialTheme.typography.titleMedium)
                Spacer(Modifier.height(8.dp))
                val steps = listOf(
                    "1. Click the button below",
                    "2. Navigate to: Android > media > com.whatsapp > WhatsApp > Media",
                    "3. Open the '.Statuses' folder",
                    "4. Tap 'USE THIS FOLDER' at the bottom"
                )
                steps.forEach { Text(it, style = MaterialTheme.typography.bodyLarge, modifier = Modifier.padding(vertical = 2.dp)) }
            }
        }

        Button(
            onClick = onGrantClick,
            modifier = Modifier.padding(top = 24.dp).fillMaxWidth(),
            shape = RoundedCornerShape(8.dp)
        ) {
            Text(if (state.errorMessage != null) "Try Again" else "Grant Folder Access")
        }
    }
}
