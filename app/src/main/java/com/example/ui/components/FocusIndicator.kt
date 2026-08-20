package com.example.ui.components

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.ui.theme.ElegantDarkAccentLilac
import kotlin.math.roundToInt

@Composable
fun FocusIndicator(
    focusPosition: Offset?,
    onAnimationEnd: () -> Unit
) {
    if (focusPosition == null) return

    val scale = remember(focusPosition) { Animatable(1.4f) }
    val alpha = remember(focusPosition) { Animatable(1f) }

    LaunchedEffect(focusPosition) {
        scale.animateTo(
            targetValue = 1.0f,
            animationSpec = tween(durationMillis = 200, easing = LinearEasing)
        )
        alpha.animateTo(
            targetValue = 0f,
            animationSpec = tween(durationMillis = 500, delayMillis = 400)
        )
        onAnimationEnd()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        val sizePx = 68.dp
        Box(
            modifier = Modifier
                .offset {
                    IntOffset(
                        (focusPosition.x - 34.dp.toPx()).roundToInt(),
                        (focusPosition.y - 34.dp.toPx()).roundToInt()
                    )
                }
                .size(sizePx)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val strokeWidth = 2.dp.toPx()
                val currentAlpha = alpha.value
                val color = ElegantDarkAccentLilac.copy(alpha = currentAlpha)
                val cornerLength = 12.dp.toPx()
                val w = size.width
                val h = size.height

                // Top-Left Corner
                drawLine(color, Offset(0f, 0f), Offset(cornerLength, 0f), strokeWidth)
                drawLine(color, Offset(0f, 0f), Offset(0f, cornerLength), strokeWidth)

                // Top-Right Corner
                drawLine(color, Offset(w, 0f), Offset(w - cornerLength, 0f), strokeWidth)
                drawLine(color, Offset(w, 0f), Offset(w, cornerLength), strokeWidth)

                // Bottom-Left Corner
                drawLine(color, Offset(0f, h), Offset(cornerLength, h), strokeWidth)
                drawLine(color, Offset(0f, h), Offset(0f, h - cornerLength), strokeWidth)

                // Bottom-Right Corner
                drawLine(color, Offset(w, h), Offset(w - cornerLength, h), strokeWidth)
                drawLine(color, Offset(w, h), Offset(w, h - cornerLength), strokeWidth)

                // Center subtle focus dot
                drawCircle(
                    color = color,
                    radius = 2.5.dp.toPx(),
                    center = Offset(w / 2f, h / 2f)
                )
            }
        }
    }
}

