package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun RuleOfThirdsGrid(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.fillMaxSize()) {
        val width = size.width
        val height = size.height
        val gridColor = Color.White.copy(alpha = 0.25f)
        val strokeWidth = 1.dp.toPx()

        // Vertical lines
        val x1 = width / 3f
        val x2 = width * 2f / 3f
        drawLine(gridColor, start = Offset(x1, 0f), end = Offset(x1, height), strokeWidth = strokeWidth)
        drawLine(gridColor, start = Offset(x2, 0f), end = Offset(x2, height), strokeWidth = strokeWidth)

        // Horizontal lines
        val y1 = height / 3f
        val y2 = height * 2f / 3f
        drawLine(gridColor, start = Offset(0f, y1), end = Offset(width, y1), strokeWidth = strokeWidth)
        drawLine(gridColor, start = Offset(0f, y2), end = Offset(width, y2), strokeWidth = strokeWidth)
    }
}
