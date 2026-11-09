package com.example.infusion_pos.shared.navigation

import androidx.compose.runtime.mutableStateListOf

/**
 * Screen Route representations for top-level tabs and subpages.
 */
sealed class ScreenRoute(val name: String) {
    data class Tab(val index: Int, val tabName: String) : ScreenRoute("tab_$index")
    data class SettingsSubpage(val subpageName: String) : ScreenRoute("settings_$subpageName")
}

/**
 * Navigation Stack Manager for maintaining screen history across tabs and subpages.
 */
class AppNavigator(initialRoute: ScreenRoute = ScreenRoute.Tab(0, "Checkout")) {
    val backStack = mutableStateListOf<ScreenRoute>(initialRoute)

    val currentRoute: ScreenRoute
        get() = backStack.lastOrNull() ?: ScreenRoute.Tab(0, "Checkout")

    val canGoBack: Boolean
        get() = backStack.size > 1

    fun navigateTo(route: ScreenRoute) {
        if (currentRoute != route) {
            backStack.add(route)
        }
    }

    fun popBackStack(): Boolean {
        if (canGoBack) {
            backStack.removeAt(backStack.lastIndex)
            return true
        }
        return false
    }

    fun clearAndNavigateTo(route: ScreenRoute) {
        backStack.clear()
        backStack.add(route)
    }
}
