package com.save.statussaver2026.ui.savedStatus

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import com.save.statussaver2026.model.StatusItem
import com.save.statussaver2026.navigation.StatusViewer
import com.save.statussaver2026.ui.componant.BottomBar
import com.save.statussaver2026.ui.dialogBox.DialogWithImage
import com.save.statussaver2026.ui.preview.FullScreenPreview
import com.save.statussaver2026.ui.root.BottomBarState
import com.save.statussaver2026.ui.share.shareFile
import com.save.statussaver2026.viewmodel.SavedViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedScreen(viewModel: SavedViewModel = viewModel(), navController: NavHostController) {


    val items by viewModel.savedItems.collectAsState()
    val context = LocalContext.current

    // States for Preview and Delete
    var selectedItem by remember { mutableStateOf<StatusItem?>(null) }
    var itemToDelete by remember { mutableStateOf<StatusItem?>(null) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    DisposableEffect(selectedItem) {
        BottomBarState.isVisible = selectedItem == null
        onDispose {
            BottomBarState.isVisible = true
        }
    }
    // This is the key: this state tells the Scaffold to hide the BottomBar
    val isPreviewOpen = selectedItem != null


    LaunchedEffect(Unit) {
        viewModel.loadSavedStatus()
    }

    Scaffold(
        topBar = {
            if (!isPreviewOpen) {
                TopAppBar(title = { Text("Saved Status") })
            }
        },

    ) { padding ->

        // Main Content
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            if (items.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No saved statuses found")
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(start = 8.dp, end = 8.dp, bottom = 72.dp)
                ) {
                    items(items) { item ->
                        SavedItemCard(
                            item = item,
                            onShare = { shareFile(context, item.uri) },
                            onDelete = {
                                itemToDelete = item
                                showDeleteDialog = true
                            },
                            onClick = {
                                // ✅ Open the overlay dialog instead of navigating
                                selectedItem = item
                            }
                        )
                    }
                }
            }
        }

        // --- FULL SCREEN OVERLAY (Acts like a Dialog) ---
        if (selectedItem != null) {
            // We use a Surface to ensure it covers the whole screen area
            Surface(
                modifier = Modifier.fillMaxSize(),
                color = MaterialTheme.colorScheme.background
            ) {
                FullScreenPreview(
                    item = selectedItem!!,
                    onClose = { selectedItem = null },
                    onShare = { shareFile(context, selectedItem!!.uri) }
                )
            }

            // Handle the system back button
            BackHandler {
                selectedItem = null
            }
        }
    }

    // --- DELETE CONFIRMATION DIALOG ---
    if (showDeleteDialog && itemToDelete != null) {
        DialogWithImage(
            onDismissRequest = {
                showDeleteDialog = false
                itemToDelete = null
            },
            onConfirmation = {
                viewModel.deleteStatus(itemToDelete!!)
                showDeleteDialog = false
                itemToDelete = null
            },
            uri = itemToDelete!!.uri
        )
    }
}