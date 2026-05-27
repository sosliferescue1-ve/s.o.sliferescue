package com.example.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = RescueRed,
    onPrimary = OnRescuePrimary,
    primaryContainer = RescueRedLight,
    onPrimaryContainer = OnRescuePrimary,
    secondary = RescueCyan,
    onSecondary = Color.White,
    tertiary = RescueOrange,
    background = RescueDark,
    onBackground = OnRescueBackground,
    surface = RescueSurface,
    onSurface = OnRescueSurface,
    surfaceVariant = RescueSurfaceVariant,
    onSurfaceVariant = OnRescueBackground
)

private val LightColorScheme = lightColorScheme(
    primary = RescueRedDark,
    onPrimary = Color.White,
    primaryContainer = RescueRed,
    onPrimaryContainer = Color.White,
    secondary = RescueCyan,
    onSecondary = Color.White,
    tertiary = RescueOrange,
    background = RescueBgLight,
    onBackground = RescueDark,
    surface = RescueSurfaceLight,
    onSurface = RescueDark,
    surfaceVariant = Color(0xFFECEFF1),
    onSurfaceVariant = RescueSurface
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // We enforce our brand colors by default to preserve the premium Emergency branding
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
