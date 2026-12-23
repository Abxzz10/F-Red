package com.fixmerah.app.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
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
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBar
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBarItem
import io.github.suqi8.coui.kmp.basic.FloatingNavigationBarScrim
import io.github.suqi8.coui.kmp.basic.Scaffold
import io.github.suqi8.coui.kmp.basic.SmallTopAppBar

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

private data class BottomItem(val route: String, val label: String, val icon: ImageVector)

private val bottomItems = listOf(
    BottomItem(Routes.HOME, "Beranda", Icons.Filled.Home),
    BottomItem(Routes.SEND, "Kirim", Icons.Filled.Send),
    BottomItem(Routes.HISTORY, "Riwayat", Icons.Filled.History),
    BottomItem(Routes.SETTINGS, "Pengaturan", Icons.Filled.Settings),
)

/**
 * Root of the app: a single COUI [Scaffold] (every `Overlay*` dialog in the app renders through
 * its popup host, so every screen must live inside this one root Scaffold) wrapping the existing
 * Navigation-Compose [NavHost]/[Routes] structure with a COUI floating pill bottom bar.
 */
@Composable
fun AppRoot(store: Store, fixEngine: FixEngine) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination
    val currentRoute = currentDestination?.route
    val currentTitle = bottomItems.firstOrNull { it.route == currentRoute }?.label ?: "F-Red"

    Scaffold(
        topBar = {
            SmallTopAppBar(title = currentTitle)
        },
        bottomBar = {
            Box {
                FloatingNavigationBarScrim(modifier = Modifier.align(Alignment.BottomCenter))
                FloatingNavigationBar {
                    bottomItems.forEach { item ->
                        val selected = currentDestination?.hierarchy?.any { it.route == item.route } == true
                        FloatingNavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = item.icon,
                            label = item.label,
                        )
                    }
                }
            }
        },
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Routes.HOME,
            modifier = Modifier.padding(innerPadding),
        ) {
            composable(Routes.HOME) {
                HomeScreen(
                    store = store,
                    onNavigate = { route -> navController.navigate(route) },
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
