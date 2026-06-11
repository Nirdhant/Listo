package com.example.listo.presentation.components

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object NoteColors {
    val lightColors = listOf(
        Color(0xFFFFFFFF), // White
        Color(0xFFF3E8FF), // Lavender Tint
        Color(0xFFE0F2FE), // Sky Blue
        Color(0xFFDCFCE7), // Mint Green
        Color(0xFFFEF3C7), // Amber Gold
        Color(0xFFFFE4E6)  // Rose Pink
    )

    // Deep slate tones for Dark Theme
    val darkColors = listOf(
        Color(0xFF131218), // Dark Slate
        Color(0xFF25183A), // Dark Purple
        Color(0xFF0C2535), // Dark Blue
        Color(0xFF142C1D), // Dark Green
        Color(0xFF352B14), // Dark Gold
        Color(0xFF3F1921)  // Dark Rose
    )

    @Composable
    fun getBackgroundColor(colorIndex: Int): Color {
        val colors = if (isSystemInDarkTheme()) darkColors else lightColors
        return colors.getOrElse(colorIndex) { colors[0] }
    }

    @Composable
    fun getTextColor(): Color {
        return if (isSystemInDarkTheme()) Color(0xFFF8FAFC) else Color(0xFF0F172A)
    }
}
