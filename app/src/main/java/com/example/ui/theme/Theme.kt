package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val JarvisColorScheme = darkColorScheme(
    primary = ArcCyan,
    onPrimary = Color.Black,
    primaryContainer = CyberSurfaceGlow,
    onPrimaryContainer = ArcCyan,
    secondary = NeonPurple,
    onSecondary = Color.White,
    tertiary = NeonGold,
    background = DeepSpaceBackground,
    onBackground = DarkTextPrimary,
    surface = CyberCardBackground,
    onSurface = DarkTextPrimary,
    surfaceVariant = CyberCardBorder,
    onSurfaceVariant = DarkTextSecondary,
    outline = ArcCyan.copy(alpha = 0.4f)
)

@Composable
fun JarvisTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = JarvisColorScheme,
        typography = Typography,
        content = content
    )
}

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    JarvisTheme(darkTheme = darkTheme, content = content)
}
