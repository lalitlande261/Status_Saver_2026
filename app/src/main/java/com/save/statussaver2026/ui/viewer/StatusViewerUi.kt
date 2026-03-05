package com.save.statussaver2026.ui.viewer

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.save.statussaver2026.coil.ImageViewer
import com.save.statussaver2026.coil.VideoPlayer
import com.save.statussaver2026.model.StatusItem
import com.save.statussaver2026.ui.root.BottomBarState
import com.save.statussaver2026.ui.share.shareFile
import com.save.statussaver2026.utils.downloadStatus


@OptIn(ExperimentalFoundationApi::class)
@Composable
fun StatusViewerUi(
    items: List<StatusItem>,
    startIndex: Int,
    onBack: () -> Unit
) {
    if (items.isEmpty()) return

    BackHandler { onBack() }

    DisposableEffect(Unit) {
        BottomBarState.isVisible = false
        onDispose { BottomBarState.isVisible = true }
    }

    val context = LocalContext.current
    val safeIndex = startIndex.coerceIn(0, items.lastIndex)

    val pagerState = rememberPagerState(
        initialPage = safeIndex,
        pageCount = { items.size }
    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
    ) {
        HorizontalPager(
            state = pagerState,
            modifier = Modifier.fillMaxSize(),
            key = { items[it].uri.toString() }
        ) { page ->
            val item = items[page]
            val isSelected = pagerState.currentPage == page

            if (item.isVideo) {
                VideoPlayer(uri = item.uri, playWhenReady = isSelected)
            } else {
                ImageViewer(uri = item.uri)
            }
        }

        TopOverlay(onBack = onBack)

        val currentItem = items[pagerState.currentPage]
        BottomOverlay(
            onDownload = {
                downloadStatus(context, currentItem.uri, currentItem.isVideo)
            },
            onShare = {
                shareFile(context, currentItem.uri)
            }
        )
    }
}
