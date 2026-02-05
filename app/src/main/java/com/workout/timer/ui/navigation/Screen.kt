package com.workout.timer.ui.navigation

/**
 * Definiert alle Navigationsrouten in der App
 */
sealed class Screen(val route: String) {
    object SessionList : Screen("session_list")
    object SessionEditor : Screen("session_editor/{sessionId}") {
        fun createRoute(sessionId: Long = 0) = "session_editor/$sessionId"
    }
    object Player : Screen("player/{sessionId}") {
        fun createRoute(sessionId: Long) = "player/$sessionId"
    }
    object Calendar : Screen("calendar")
    object Statistics : Screen("statistics")
    object Settings : Screen("settings")
    object Reminders : Screen("reminders")
}
