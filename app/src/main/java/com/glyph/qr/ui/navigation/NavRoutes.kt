package com.glyph.qr.ui.navigation

sealed class Screen(val route: String, val title: String) {
    data object Home : Screen("home", "Glyph")
    data object Create : Screen("create", "Create")
    data object Scan : Screen("scan", "Scanner")
    data object Library : Screen("library", "Library")
    data object Utilities : Screen("utilities", "Tools")
    data object Settings : Screen("settings", "Settings")
    data object Customizer : Screen("customizer/{rawValue}/{format}", "Customize Studio") {
        fun createRoute(rawValue: String, format: String): String {
            val encoded = android.net.Uri.encode(rawValue)
            return "customizer/$encoded/$format"
        }
    }
    data object Result : Screen("result/{rawValue}/{format}", "Scan Result") {
        fun createRoute(rawValue: String, format: String): String {
            val encoded = android.net.Uri.encode(rawValue)
            return "result/$encoded/$format"
        }
    }
    data object Batch : Screen("batch", "Batch Tools")
}
