package com.example.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val SkylineDarkScheme = darkColorScheme(
    primary = Color(0xFF7CC6FE),
    onPrimary = Color(0xFF072540),
    secondary = SunGold,
    onSecondary = Color(0xFF2C1B00),
    tertiary = Color(0xFFA8DADC),
    background = MidnightIndigo,
    onBackground = Color.White,
    surface = Color(0xFF14223D),
    onSurface = Color.White,
    surfaceVariant = Color(0xFF1D3154),
    onSurfaceVariant = Color(0xFFD0DEFF),
    outline = Color(0x40FFFFFF),
)

@Composable
fun SkylineTheme(
    content: @Composable () -> Unit,
) {
    MaterialTheme(
        colorScheme = SkylineDarkScheme,
        typography = SkylineTypography,
        content = content,
    )
}
