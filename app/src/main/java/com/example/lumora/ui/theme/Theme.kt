package com.example.lumora.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = LumoraGold,
    onPrimary = LumoraDarkBg,
    primaryContainer = LumoraSurface,
    onPrimaryContainer = LumoraGold,
    secondary = LumoraCream,
    onSecondary = LumoraDarkBg,
    secondaryContainer = LumoraBorder,
    onSecondaryContainer = LumoraCream,
    tertiary = LumoraGold,
    onTertiary = LumoraDarkBg,
    background = LumoraDarkBg,
    onBackground = LumoraTextLight,
    surface = LumoraSurface,
    onSurface = LumoraTextLight,
    surfaceVariant = LumoraSurface,
    onSurfaceVariant = LumoraTextMuted,
    outline = LumoraBorder,
    surfaceContainer = LumoraSurface,
    surfaceContainerHigh = LumoraBorder
)

private val LightColorScheme = lightColorScheme(
    primary = LumoraGold,
    onPrimary = LumoraDarkBg,
    secondary = LumoraCream,
    onSecondary = LumoraDarkBg,
    background = LumoraDarkBg,
    onBackground = LumoraTextLight,
    surface = LumoraSurface,
    onSurface = LumoraTextLight,
    surfaceVariant = LumoraSurface,
    onSurfaceVariant = LumoraTextMuted,
    outline = LumoraBorder
)

@Composable
fun LumoraTheme(
    darkTheme: Boolean = true, // Dark-first aesthetic by default
    dynamicColor: Boolean = false, // Preserve brand palette by default
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window
            if (window != null) {
                window.statusBarColor = LumoraDarkBg.toArgb()
                window.navigationBarColor = LumoraDarkBg.toArgb()
                WindowCompat.getInsetsController(window, view).isAppearanceLightStatusBars = false
                WindowCompat.getInsetsController(window, view).isAppearanceLightNavigationBars = false
            }
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
