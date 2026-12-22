package com.fixmerah.app.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.fixmerah.app.data.FixEngine
import com.fixmerah.app.data.Store
import com.fixmerah.app.ui.screens.GmailAccountsScreen
import com.fixmerah.app.ui.screens.HistoryScreen
import com.fixmerah.app.ui.screens.HomeScreen
import com.fixmerah.app.ui.screens.ReceiversScreen
import com.fixmerah.app.ui.screens.SendFixScreen
import com.fixmerah.app.ui.screens.SettingsScreen
import com.fixmerah.app.ui.screens.TemplatesScreen

/** Rute-rute layar aplikasi. */
object Routes {
    const val HOME = "home"
    const val SEND = "send"
    const val GMAIL = "gmail"
    const val RECEIVERS = "receivers"
    const val TEMPLATES = "templates"
    const val HISTORY = "history"
    const val SETTINGS = "settings"
}

private data class BottomItem(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val bottomItems = listOf(
    BottomItem(Routes.HOME, "Beranda", Icons.Filled.Home),
    BottomItem(Routes.SEND, "Kirim", Icons.Filled.Send),
    BottomItem(Routes.HISTORY, "Riwayat", Icons.Filled.History),
    BottomItem(Routes.SETTINGS, "Pengaturan", Icons.Filled.Settings),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppRoot(store: Store, fixEngine: FixEngine) {
    val navController = rememberNavController()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Fix Merah") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        bottomBar = {
            NavigationBar {
                val backStackEntry by navController.currentBackStackEntryAsState()
                val currentDestination = backStackEntry?.destination
                bottomItems.forEach { item ->
                    val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                    NavigationBarItem(
                        selected = selected,
                        onClick = {
                            navController.navigate(item.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = { Icon(item.icon, contentDescription = item.label) },
                        label = { Text(item.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    store = store,
                    onNavigate = { route -> navController.navigate(route) }
                )
            }
            composable(Routes.SEND) {
                SendFixScreen(store = store, fixEngine = fixEngine)
            }
            composable(Routes.GMAIL) {
                GmailAccountsScreen(store = store)
            }
            composable(Routes.RECEIVERS) {
                ReceiversScreen(store = store)
            }
            composable(Routes.TEMPLATES) {
                TemplatesScreen(store = store)
            }
            composable(Routes.HISTORY) {
                HistoryScreen(store = store)
            }
            composable(Routes.SETTINGS) {
                SettingsScreen(store = store)
            }
        }
    }
}
