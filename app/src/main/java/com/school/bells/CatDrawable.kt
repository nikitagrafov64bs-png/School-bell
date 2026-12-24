package com.school.bells

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class CatMood { STUDY, BREAK, SLEEP }

@Composable
fun CatDrawable(mood: CatMood, size: Dp = 90.dp) {
    Canvas(modifier = Modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val fur = Color(0xFFFFB74D)
        val dark = Color(0xFF3E2723)

        // тело
        drawOval(
            color = fur,
            topLeft = Offset(w * 0.15f, h * 0.45f),
            size = Size(w * 0.7f, h * 0.5f)
        )
        // голова
        drawCircle(color = fur, radius = w * 0.22f, center = Offset(w * 0.5f, h * 0.38f))

        // уши
        val earL = Path().apply {
            moveTo(w * 0.30f, h * 0.25f)
            lineTo(w * 0.22f, h * 0.08f)
            lineTo(w * 0.40f, h * 0.20f)
            close()
        }
        val earR = Path().apply {
            moveTo(w * 0.70f, h * 0.25f)
            lineTo(w * 0.78f, h * 0.08f)
            lineTo(w * 0.60f, h * 0.20f)
            close()
        }
        drawPath(earL, fur)
        drawPath(earR, fur)

        // глаза
        if (mood == CatMood.SLEEP) {
            drawLine(dark, Offset(w * 0.40f, h * 0.38f), Offset(w * 0.46f, h * 0.38f), strokeWidth = 3f)
            drawLine(dark, Offset(w * 0.54f, h * 0.38f), Offset(w * 0.60f, h * 0.38f), strokeWidth = 3f)
        } else {
            drawCircle(dark, radius = w * 0.025f, center = Offset(w * 0.43f, h * 0.38f))
            drawCircle(dark, radius = w * 0.025f, center = Offset(w * 0.57f, h * 0.38f))
        }

        // нос
        drawCircle(Color(0xFFE57373), radius = w * 0.015f, center = Offset(w * 0.5f, h * 0.43f))

        // усы
        drawLine(dark, Offset(w * 0.30f, h * 0.44f), Offset(w * 0.40f, h * 0.46f), strokeWidth = 2f)
        drawLine(dark, Offset(w * 0.30f, h * 0.48f), Offset(w * 0.40f, h * 0.48f), strokeWidth = 2f)
        drawLine(dark, Offset(w * 0.70f, h * 0.44f), Offset(w * 0.60f, h * 0.46f), strokeWidth = 2f)
        drawLine(dark, Offset(w * 0.70f, h * 0.48f), Offset(w * 0.60f, h * 0.48f), strokeWidth = 2f)
    }
}
