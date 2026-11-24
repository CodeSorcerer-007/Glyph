package com.glyph.qr.ui

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircle
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.QrCodeScanner
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.glyph.qr.core.model.BarcodeFormat
import com.glyph.qr.ui.batch.BatchScreen
import com.glyph.qr.ui.create.CustomizationStudioScreen
import com.glyph.qr.ui.create.GeneratorScreen
import com.glyph.qr.ui.home.HomeScreen
import com.glyph.qr.ui.library.LibraryScreen
import com.glyph.qr.ui.result.ResultScreen
import com.glyph.qr.ui.scanner.ScannerScreen
import com.glyph.qr.ui.settings.SettingsScreen
import com.glyph.qr.ui.utilities.UtilitiesScreen
import com.glyph.qr.ui.navigation.Screen

data class BottomNavItem(
    val route: String,
    val title: String,
    val icon: ImageVector
)

val BottomNavItems = listOf(
    BottomNavItem(Screen.Home.route, "Home", Icons.Default.Home),
    BottomNavItem(Screen.Create.route, "Create", Icons.Default.AddCircle),
    BottomNavItem(Screen.Scan.route, "Scan", Icons.Default.QrCodeScanner),
    BottomNavItem(Screen.Library.route, "Library", Icons.Default.Folder),
    BottomNavItem(Screen.Utilities.route, "Tools", Icons.Default.Build)
)

@Composable
fun MainScaffold() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination?.route

    // Hide bottom navigation on full-screen scanner and customizer
    val showBottomBar = currentDestination in listOf(
        Screen.Home.route,
        Screen.Create.route,
        Screen.Library.route,
        Screen.Utilities.route,
        Screen.Settings.route,
        Screen.Batch.route
    )

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        bottomBar = {
            if (showBottomBar) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    contentColor = MaterialTheme.colorScheme.onSurface
                ) {
                    BottomNavItems.forEach { item ->
                        val selected = currentDestination == item.route
                        NavigationBarItem(
                            selected = selected,
                            onClick = {
                                navController.navigate(item.route) {
                                    popUpTo(navController.graph.findStartDestination().id) {
                                        saveState = true
                                    }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.title) },
                            label = { Text(item.title, style = MaterialTheme.typography.labelSmall) },
                            colors = NavigationBarItemDefaults.colors(
                                selectedIconColor = MaterialTheme.colorScheme.primary,
                                selectedTextColor = MaterialTheme.colorScheme.primary,
                                indicatorColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                        )
                    }
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    navController = navController,
                    onNavigateToScan = { navController.navigate(Screen.Scan.route) },
                    onNavigateToCreate = { navController.navigate(Screen.Create.route) },
                    onNavigateToLibrary = { navController.navigate(Screen.Library.route) },
                    onNavigateToBatch = { navController.navigate(Screen.Batch.route) },
                    onNavigateToSettings = { navController.navigate(Screen.Settings.route) },
                    onNavigateToUtilities = { navController.navigate(Screen.Utilities.route) },
                    onOpenResult = { raw, fmt -> navController.navigate(Screen.Result.createRoute(raw, fmt.name)) }
                )
            }
            composable(Screen.Create.route) {
                GeneratorScreen(
                    navController = navController,
                    onNavigateToCustomizer = { raw, fmt ->
                        navController.navigate(Screen.Customizer.createRoute(raw, fmt.name))
                    }
                )
            }
            composable(Screen.Scan.route) {
                ScannerScreen(
                    onBarcodeScanned = { item ->
                        navController.navigate(Screen.Result.createRoute(item.rawValue, item.format.name)) {
                            popUpTo(Screen.Scan.route) { inclusive = false }
                        }
                    },
                    onBack = { navController.popBackStack() }
                )
            }
            composable(Screen.Library.route) {
                LibraryScreen(
                    onOpenResult = { raw, fmt ->
                        navController.navigate(Screen.Result.createRoute(raw, fmt.name))
                    }
                )
            }
            composable(Screen.Utilities.route) {
                UtilitiesScreen(navController = navController)
            }
            composable(Screen.Settings.route) {
                SettingsScreen(onBack = { navController.popBackStack() })
            }
            composable(Screen.Batch.route) {
                BatchScreen(onBack = { navController.popBackStack() })
            }
            composable(
                route = Screen.Result.route,
                arguments = listOf(
                    navArgument("rawValue") { type = NavType.StringType },
                    navArgument("format") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val rawValue = backStackEntry.arguments?.getString("rawValue") ?: ""
                val formatStr = backStackEntry.arguments?.getString("format") ?: "QR_CODE"
                val format = try { BarcodeFormat.valueOf(formatStr) } catch (_: Exception) { BarcodeFormat.QR_CODE }
                ResultScreen(
                    rawValue = android.net.Uri.decode(rawValue),
                    format = format,
                    navController = navController
                )
            }
            composable(
                route = Screen.Customizer.route,
                arguments = listOf(
                    navArgument("rawValue") { type = NavType.StringType },
                    navArgument("format") { type = NavType.StringType }
                )
            ) { backStackEntry ->
                val rawValue = backStackEntry.arguments?.getString("rawValue") ?: ""
                val formatStr = backStackEntry.arguments?.getString("format") ?: "QR_CODE"
                val format = try { BarcodeFormat.valueOf(formatStr) } catch (_: Exception) { BarcodeFormat.QR_CODE }
                CustomizationStudioScreen(
                    rawValue = android.net.Uri.decode(rawValue),
                    format = format,
                    onBack = { navController.popBackStack() }
                )
            }
        }
    }
}
