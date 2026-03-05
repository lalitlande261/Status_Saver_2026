package com.save.statussaver2026.ui.componant

import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.SegmentedButtonDefaults.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.compose.currentBackStackEntryAsState
import com.save.statussaver2026.navigation.BottomNavItem

@Composable

fun BottomBar(navController: NavHostController) {

    val navBackStackEntry by navController.currentBackStackEntryAsState()

    val currentDestination = navBackStackEntry?.destination



    val items = listOf(

        BottomNavItem.Home,

        BottomNavItem.Saved,

        BottomNavItem.Setting

    )



    NavigationBar {

        items.forEach { item ->

// Use hasRoute with the class type for type-safety

            val isSelected = currentDestination?.hasRoute(item.route::class) == true



            NavigationBarItem(

                selected = isSelected,

                label = { Text(item.label) },

                icon = {

                    Icon(

                        painter = painterResource(id = item.icon),

                        contentDescription = item.label,

                        modifier = Modifier.size(24.dp)

                    )

                },

                onClick = {

// Navigate using the OBJECT, not a String

                    navController.navigate(item.route) {

                        popUpTo(navController.graph.findStartDestination().id) {

                            saveState = true

                        }

                        launchSingleTop = true

                        restoreState = true

                    }

                }

            )

        }

    }

}

