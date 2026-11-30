package com.exho.music.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ExhoColors = darkColorScheme(
    primary = Color(0xFFD2F878),
    onPrimary = Color(0xFF17200D),
    secondary = Color(0xFF8FC9A5),
    background = Color(0xFF0B100D),
    surface = Color(0xFF111813),
    onSurface = Color(0xFFF2F5F0)
)

@Composable
fun ExhoTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ExhoColors, content = content)
}
