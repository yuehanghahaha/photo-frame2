package com.renjian.liuyingpu.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val colorScheme = lightColorScheme(
    primary = Color(0xFF6E7F78),
    secondary = Color(0xFF8C4A3F),
    background = Color(0xFFFAF8F2),
    surface = Color(0xFFFAF8F2),
    onPrimary = Color.White,
    onBackground = Color(0xFF242321),
    onSurface = Color(0xFF242321)
)

@Composable
fun LiuyingpuTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = colorScheme,
        typography = MaterialTheme.typography,
        content = content
    )
}
