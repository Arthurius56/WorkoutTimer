package com.workout.timer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Insights
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.workout.timer.data.preferences.UserPreferences
import com.workout.timer.ui.navigation.Screen
import com.workout.timer.ui.screens.calendar.CalendarScreen
import com.workout.timer.ui.screens.editor.SessionEditorScreen
import com.workout.timer.ui.screens.player.PlayerScreen
import com.workout.timer.ui.screens.reminder.ReminderScreen
import com.workout.timer.ui.screens.sessionlist.SessionListScreen
import com.workout.timer.ui.screens.settings.SettingsScreen
import com.workout.timer.ui.screens.statistics.StatisticsScreen
import com.workout.timer.ui.theme.ThemeColors
import com.workout.timer.ui.theme.WorkoutTimerTheme

class MainActivity : ComponentActivity() {
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        
        setContent {
            val context = LocalContext.current
            val userPreferences = UserPreferences(context)
            
            val primaryColorValue by userPreferences.primaryColor.collectAsState(initial = null)
            val accentColorValue by userPreferences.accentColor.collectAsState(initial = null)
            val darkModeEnabled by userPreferences.darkModeEnabled.collectAsState(initial = false)
            
            val primaryColor = primaryColorValue?.let { Color(it.toULong()) } ?: ThemeColors.BluePrimary
            val accentColor = accentColorValue?.let { Color(it.toULong()) } ?: ThemeColors.BlueAccent
            
            WorkoutTimerTheme(
                darkTheme = darkModeEnabled,
                primaryColor = primaryColor,
                accentColor = accentColor
            ) {
                MainScreen()
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScreen() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    
    val showBottomNav = currentDestination?.route !in listOf(
        Screen.Player.route,
        Screen.SessionEditor.route,
        Screen.Settings.route,
        Screen.Reminders.route
    )
    
    Scaffold(
        bottomBar = {
            if (showBottomNav) {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Home, "Home") },
                        label = { Text("Workout") },
                        selected = currentDestination?.hierarchy?.any { 
                            it.route == Screen.SessionList.route 
                        } == true,
                        onClick = {
                            navController.navigate(Screen.SessionList.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                    
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.CalendarMonth, "Calendar") },
                        label = { Text("Kalender") },
                        selected = currentDestination?.hierarchy?.any { 
                            it.route == Screen.Calendar.route 
                        } == true,
                        onClick = {
                            navController.navigate(Screen.Calendar.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                    
                    NavigationBarItem(
                        icon = { Icon(Icons.Default.Insights, "Statistics") },
                        label = { Text("Statistiken") },
                        selected = currentDestination?.hierarchy?.any { 
                            it.route == Screen.Statistics.route 
                        } == true,
                        onClick = {
                            navController.navigate(Screen.Statistics.route) {
                                popUpTo(navController.graph.findStartDestination().id) { saveState = true }
                                launchSingleTop = true
                                restoreState = true
                            }
                        }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.SessionList.route,
            modifier = Modifier.fillMaxSize().padding(innerPadding)
        ) {
            composable(Screen.SessionList.route) {
                SessionListScreen(navController = navController)
            }
            
            composable(
                route = Screen.SessionEditor.route,
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType; defaultValue = 0L })
            ) { backStackEntry ->
                val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: 0L
                SessionEditorScreen(sessionId = sessionId, navController = navController)
            }
            
            composable(
                route = Screen.Player.route,
                arguments = listOf(navArgument("sessionId") { type = NavType.LongType })
            ) { backStackEntry ->
                val sessionId = backStackEntry.arguments?.getLong("sessionId") ?: 0L
                PlayerScreen(sessionId = sessionId, navController = navController)
            }
            
            composable(Screen.Calendar.route) {
                CalendarScreen()
            }
            
            composable(Screen.Statistics.route) {
                StatisticsScreen()
            }
            
            composable(Screen.Settings.route) {
                SettingsScreen(navController = navController)
            }
            
            composable(Screen.Reminders.route) {
                ReminderScreen(navController = navController)
            }
        }
    }
}
