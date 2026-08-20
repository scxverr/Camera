package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.ElegantDarkAccentLilac
import kotlin.math.abs

@Composable
fun ZoomControlBar(
    currentZoom: Float,
    minZoom: Float,
    maxZoom: Float,
    onZoomChange: (Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val zoomLevels = listOf(0.5f, 1.0f, 2.0f, 5.0f).filter { it in minZoom..maxZoom }
    val effectiveLevels = if (zoomLevels.isEmpty()) listOf(1.0f) else zoomLevels

    Row(
        modifier = modifier
            .clip(CircleShape)
            .background(Color.Black.copy(alpha = 0.6f))
            .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        effectiveLevels.forEach { level ->
            val isSelected = abs(currentZoom - level) < 0.15f
            val bgColor by animateColorAsState(
                targetValue = if (isSelected) Color.White.copy(alpha = 0.15f) else Color.Transparent,
                animationSpec = tween(200),
                label = "zoom_pill_bg"
            )
            val textColor by animateColorAsState(
                targetValue = if (isSelected) Color.White else ElegantDarkAccentLilac,
                animationSpec = tween(200),
                label = "zoom_text_color"
            )

            val levelText = if (level == 0.5f) ".5x" else if (level == level.toInt().toFloat()) "${level.toInt()}x" else "${level}x"

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(16.dp))
                    .background(bgColor)
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null
                    ) { onZoomChange(level) }
                    .padding(horizontal = 10.dp, vertical = 5.dp)
                    .testTag("zoom_btn_${level}x"),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = levelText,
                    color = textColor,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

