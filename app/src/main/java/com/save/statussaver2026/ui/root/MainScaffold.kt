package com.save.statussaver2026.ui.root

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.save.statussaver2026.navigation.AppNavGraph
import com.save.statussaver2026.ui.componant.BottomBar


@Composable
fun MainScaffold() {

    val navController = rememberNavController()



    Scaffold(
        bottomBar = {
            AnimatedVisibility(
                visible =  BottomBarState.isVisible,
                enter = slideInVertically { it },
                exit = slideOutVertically { it }
            ) {
                BottomBar(navController)
            }
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()

        ) {
            AppNavGraph(navController)
        }
    }
}
