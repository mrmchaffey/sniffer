package com.example.sniffer.ui

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bluetooth
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.sniffer.SnifferViewModel

sealed class Destination(val route: String) {
    data object Connect : Destination("connect")
    data object Live : Destination("live")
    data object Logs : Destination("logs")
}

@Composable
fun SnifferNavHost(viewModel: SnifferViewModel) {
    val navController = rememberNavController()
    Scaffold(
        bottomBar = { BottomNav(navController) }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = Destination.Connect.route,
            modifier = Modifier
        ) {
            composable(Destination.Connect.route) {
                ConnectScreen(viewModel, padding)
            }
            composable(Destination.Live.route) {
                LiveScreen(viewModel, padding)
            }
            composable(Destination.Logs.route) {
                LogsScreen(viewModel, padding)
            }
        }
    }
}

@Composable
private fun BottomNav(navController: NavHostController) {
    val items = listOf(Destination.Connect, Destination.Live, Destination.Logs)
    val backStackEntry by navController.currentBackStackEntryAsState()
    NavigationBar {
        items.forEach { dest ->
            val selected = backStackEntry?.destination?.route == dest.route
            NavigationBarItem(
                selected = selected,
                onClick = { navController.navigate(dest.route) },
                icon = {
                    when (dest) {
                        Destination.Connect -> Icon(Icons.Filled.Bluetooth, contentDescription = "Connect")
                        Destination.Live -> Icon(Icons.Filled.Timeline, contentDescription = "Live")
                        Destination.Logs -> Icon(Icons.Filled.List, contentDescription = "Logs")
                    }
                },
                label = null
            )
        }
    }
}
