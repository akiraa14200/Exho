package com.exho.music.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val ExhoColors = darkColorScheme(
    primary = Color(0xFFD5F77B),
    onPrimary = Color(0xFF101610),
    secondary = Color(0xFF9BCB9E),
    background = Color(0xFF080D09),
    surface = Color(0xFF111813),
    onBackground = Color(0xFFF5F8F2),
    onSurface = Color(0xFFF5F8F2)
)

@Composable
fun ExhoTheme(content: @Composable () -> Unit) {
    MaterialTheme(colorScheme = ExhoColors, content = content)
}
