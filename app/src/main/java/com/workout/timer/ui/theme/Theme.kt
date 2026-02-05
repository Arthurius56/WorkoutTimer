package com.workout.timer.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

// Custom Color Scheme für User-Wählbare Farben
data class CustomColors(
    val primaryColor: Color,
    val accentColor: Color,
    val primaryGradient: Brush,
    val accentGradient: Brush,
    val cardGradient: Brush
)

// Standard Theme Colors (Default wenn User nichts wählt)
object ThemeColors {
    // Blau Theme (Standard)
    val BluePrimary = Color(0xFF1E88E5)
    val BlueAccent = Color(0xFFFF6F00)
    
    // Alternative Themes
    val PurplePrimary = Color(0xFF7E57C2)
    val PurpleAccent = Color(0xFFFF4081)
    
    val GreenPrimary = Color(0xFF43A047)
    val GreenAccent = Color(0xFFFFB300)
    
    val RedPrimary = Color(0xFFE53935)
    val RedAccent = Color(0xFF00ACC1)
}

// Helper: Erstellt Gradienten basierend auf Hauptfarbe
fun createGradients(primary: Color, accent: Color): CustomColors {
    // Hellere Variante für Gradienten
    val primaryLight = primary.copy(alpha = 0.7f)
    val accentLight = accent.copy(alpha = 0.7f)
    
    return CustomColors(
        primaryColor = primary,
        accentColor = accent,
        primaryGradient = Brush.verticalGradient(
            colors = listOf(primary, primaryLight)
        ),
        accentGradient = Brush.verticalGradient(
            colors = listOf(accent, accentLight)
        ),
        cardGradient = Brush.verticalGradient(
            colors = listOf(
                Color.White,
                Color(0xFFF5F5F5)
            )
        )
    )
}

// CompositionLocal für Custom Colors
val LocalCustomColors = staticCompositionLocalOf {
    createGradients(ThemeColors.BluePrimary, ThemeColors.BlueAccent)
}

private fun getLightColorScheme(primary: Color) = lightColorScheme(
    primary = primary,
    onPrimary = Color.White,
    primaryContainer = primary.copy(alpha = 0.1f),
    onPrimaryContainer = primary,
    secondary = Color(0xFF6200EE),
    onSecondary = Color.White,
    background = Color(0xFFFAFAFA),
    onBackground = Color(0xFF1C1B1F),
    surface = Color.White,
    onSurface = Color(0xFF1C1B1F),
)

private fun getDarkColorScheme(primary: Color) = darkColorScheme(
    primary = primary.copy(alpha = 0.8f),
    onPrimary = Color.White,
    primaryContainer = primary.copy(alpha = 0.2f),
    onPrimaryContainer = primary.copy(alpha = 0.9f),
    secondary = Color(0xFFBB86FC),
    onSecondary = Color.Black,
    background = Color(0xFF1C1B1F),
    onBackground = Color(0xFFE6E1E5),
    surface = Color(0xFF2D2D2D),
    onSurface = Color(0xFFE6E1E5),
)

@Composable
fun WorkoutTimerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    primaryColor: Color = ThemeColors.BluePrimary,
    accentColor: Color = ThemeColors.BlueAccent,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) {
        getDarkColorScheme(primaryColor)
    } else {
        getLightColorScheme(primaryColor)
    }
    
    val customColors = createGradients(primaryColor, accentColor)
    
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb()
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme
        }
    }

    CompositionLocalProvider(LocalCustomColors provides customColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            content = content
        )
    }
}

// Extension für einfachen Zugriff
val MaterialTheme.customColors: CustomColors
    @Composable
    get() = LocalCustomColors.current
