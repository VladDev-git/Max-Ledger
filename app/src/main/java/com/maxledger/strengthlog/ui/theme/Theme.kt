package com.maxledger.strengthlog.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColors = lightColorScheme(
    primary = Color(0xFFFF7A00),
    onPrimary = Color(0xFF111111),
    secondary = Color(0xFF2C2C2C),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF4F4F4),
    onBackground = Color(0xFF111111),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF111111),
    surfaceVariant = Color(0xFFE7E7E7),
    outline = Color(0xFFB8B8B8)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFFF8A1F),
    onPrimary = Color(0xFF0F0F0F),
    secondary = Color(0xFFEAEAEA),
    onSecondary = Color(0xFF101010),
    background = Color(0xFF0A0A0A),
    onBackground = Color(0xFFF2F2F2),
    surface = Color(0xFF141414),
    onSurface = Color(0xFFF2F2F2),
    surfaceVariant = Color(0xFF232323),
    outline = Color(0xFF606060)
)

@Composable
fun MaxLedgerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = Typography,
        content = content
    )
}