package com.rajdeep.flow.presentation.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = FlowPrimary, // Updated
    onPrimary = White,
    secondary = Secondary, // Keep or update as needed
    onSecondary = White,
    tertiary = Accent,    // Keep or update as needed
    onTertiary = White,
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = SurfaceVariantDark,
    onSurfaceVariant = TextSecondaryDark,
    error = Error,
    onError = White,
    outline = BorderDark
)

private val LightColorScheme = lightColorScheme(
    primary = FlowPrimary, // Updated
    onPrimary = White,
    secondary = Secondary, // Keep or update as needed
    onSecondary = White,
    tertiary = Accent,    // Keep or update as needed
    onTertiary = White,
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceVariantLight,
    onSurfaceVariant = TextSecondaryLight,
    error = Error,
    onError = White,
    outline = BorderLight
    /* Other default colors to override if needed */
)

@Composable
fun FlowTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = colorScheme.primary.toArgb() // This will now use FlowPrimary
            WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = !darkTheme // Adjust if FlowPrimary is very light
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = Shapes,
        content = content
    )
}
