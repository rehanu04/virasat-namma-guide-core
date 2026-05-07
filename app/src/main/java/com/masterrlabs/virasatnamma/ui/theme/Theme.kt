package com.masterrlabs.virasatnamma.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// ─── Kadamba Modern Palette (new theme additions) ────────────────────────────
val Sandstone = Color(0xFF836C54)
val Terracotta = Color(0xFF63462D)
val SereneWhite = Color(0xFFF7F9F5)
val TextDark = Color(0xFF2D241C)

private val KadambaColorScheme = lightColorScheme(
    primary = Sandstone,
    onPrimary = Color.White,
    secondary = Terracotta,
    onSecondary = Color.White,
    background = SereneWhite,
    onBackground = TextDark,
    surface = Color.White,
    onSurface = TextDark
)

@Composable
fun VirasatTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = KadambaColorScheme,
        // Using explicit M3 Typography() constructor to avoid kotlin.text.Typography collision
        typography = Typography(),
        content = content
    )
}