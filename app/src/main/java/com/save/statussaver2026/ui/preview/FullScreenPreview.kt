package com.save.statussaver2026.ui.preview

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.save.statussaver2026.coil.ImageViewer
import com.save.statussaver2026.coil.VideoPlayer
import com.save.statussaver2026.model.StatusItem
import com.save.statussaver2026.ui.share.shareFile

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FullScreenPreview(
    item: StatusItem,
    onClose: () -> Unit,
    onShare: () -> Unit
) {
    val context = LocalContext.current

    // This Surface ensures the background is solid and covers everything
    Surface(
        modifier = Modifier.fillMaxSize(),
        color = MaterialTheme.colorScheme.background
    ) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { Text(if (item.isVideo) "Video" else "Image") },
                    navigationIcon = {
                        IconButton(onClick = onClose) {
                            Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = { shareFile(context, item.uri) }) {
                            Icon(Icons.Default.Share, contentDescription = "Share")
                        }
                    }
                )
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                if (item.isVideo) {
                    VideoPlayer(uri = item.uri, playWhenReady = true, modifier = Modifier.fillMaxSize())
                } else {
                    ImageViewer(uri = item.uri)
                }
            }
        }
    }

    // Intercept physical back button

}