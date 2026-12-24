package com.school.bells

import androidx.compose.ui.graphics.Color

data class AppTheme(
    val name: String,
    val bgTop: Color,
    val bgBottom: Color,
    val accent: Color,
    val card: Color,
    val text: Color,
    val subText: Color
)

object Themes {
    val list = listOf(
        AppTheme("Стекло", Color(0xFF0A0E17), Color(0xFF131C2E), Color(0xFF4FC3F7), Color(0x22FFFFFF), Color.White, Color(0xB3FFFFFF)),
        AppTheme("Космос", Color(0xFF0B0221), Color(0xFF1A0B3B), Color(0xFFB388FF), Color(0x22FFFFFF), Color.White, Color(0xB3FFFFFF)),
        AppTheme("Кот", Color(0xFF1A1208), Color(0xFF2A1C0A), Color(0xFFFFAB40), Color(0x22FFFFFF), Color.White, Color(0xB3FFFFFF)),
        AppTheme("Минимал", Color(0xFFF5F7FA), Color(0xFFFFFFFF), Color(0xFF2196F3), Color(0xFFE3F2FD), Color(0xFF111827), Color(0xFF6B7280))
    )
}
