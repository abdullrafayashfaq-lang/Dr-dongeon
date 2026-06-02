package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val GameColorScheme = darkColorScheme(
    primary = RadiantGreen,
    secondary = AncientAmber,
    tertiary = MysticCyan,
    background = DarkObisidan,
    surface = DeepCharcoal,
    onPrimary = Color.Black,
    onSecondary = Color.Black,
    onBackground = PureWhite,
    onSurface = PureWhite,
    error = RedLava
)

@Composable
fun MyApplicationTheme(
    darkTheme: Boolean = true, // Force dark mode for dungeon vibe
    dynamicColor: Boolean = false, // Bypass dynamic colors
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = GameColorScheme,
        typography = Typography,
        content = content
    )
}
