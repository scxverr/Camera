package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlashOff
import androidx.compose.material.icons.filled.FlashOn
import androidx.compose.material.icons.filled.Grid3x3
import androidx.compose.material.icons.filled.GridOff
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MicOff
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.camera.RecordingStatus
import com.example.camera.VideoQualityOption
import com.example.ui.theme.ElegantDarkAccentLilac
import com.example.ui.theme.ElegantDarkBorder
import com.example.ui.theme.ElegantDarkCoral
import com.example.ui.theme.ElegantDarkSurface
import com.example.ui.theme.ElegantDarkSurfaceVariant
import com.example.ui.theme.ElegantDarkTextMuted
import com.example.ui.theme.ElegantDarkTextPrimary
import com.example.ui.theme.ElegantDarkTextSecondary

@Composable
fun CameraTopBar(
    recordingStatus: RecordingStatus,
    formattedTime: String,
    isTorchOn: Boolean,
    isAudioEnabled: Boolean,
    showGrid: Boolean,
    selectedQuality: VideoQualityOption,
    onToggleTorch: () -> Unit,
    onToggleAudio: () -> Unit,
    onToggleGrid: () -> Unit,
    onSelectQuality: (VideoQualityOption) -> Unit,
    modifier: Modifier = Modifier
) {
    val isRecording = recordingStatus == RecordingStatus.RECORDING || recordingStatus == RecordingStatus.PAUSED
    var showQualityMenu by remember { mutableStateOf(false) }

    val blinkTransition = rememberInfiniteTransition(label = "blink")
    val dotAlpha by blinkTransition.animateFloat(
        initialValue = 1f,
        targetValue = if (recordingStatus == RecordingStatus.RECORDING) 0.25f else 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(500),
            repeatMode = RepeatMode.Reverse
        ),
        label = "dot_alpha"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header Row with circular #44474E containers
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Flash/Torch button
            IconButton(
                onClick = onToggleTorch,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ElegantDarkSurfaceVariant)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                    .testTag("torch_toggle_button")
            ) {
                Icon(
                    imageVector = if (isTorchOn) Icons.Default.FlashOn else Icons.Default.FlashOff,
                    contentDescription = "Toggle Flash",
                    tint = if (isTorchOn) ElegantDarkAccentLilac else ElegantDarkTextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Audio mute/unmute button
            IconButton(
                onClick = onToggleAudio,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ElegantDarkSurfaceVariant)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                    .testTag("audio_toggle_button")
            ) {
                Icon(
                    imageVector = if (isAudioEnabled) Icons.Default.Mic else Icons.Default.MicOff,
                    contentDescription = "Toggle Audio Recording",
                    tint = if (isAudioEnabled) ElegantDarkTextPrimary else ElegantDarkCoral,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Grid toggle button
            IconButton(
                onClick = onToggleGrid,
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(ElegantDarkSurfaceVariant)
                    .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                    .testTag("grid_toggle_button")
            ) {
                Icon(
                    imageVector = if (showGrid) Icons.Default.Grid3x3 else Icons.Default.GridOff,
                    contentDescription = "Toggle Composition Grid",
                    tint = if (showGrid) ElegantDarkAccentLilac else ElegantDarkTextPrimary,
                    modifier = Modifier.size(20.dp)
                )
            }

            // Quality selector dropdown button
            Box {
                Row(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(ElegantDarkSurfaceVariant)
                        .border(1.dp, Color.White.copy(alpha = 0.08f), CircleShape)
                        .clickable(enabled = !isRecording) { showQualityMenu = true }
                        .padding(horizontal = 12.dp, vertical = 8.dp)
                        .testTag("quality_selector_button"),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = selectedQuality.label,
                        color = if (isRecording) ElegantDarkTextMuted else ElegantDarkTextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 0.5.sp
                    )
                    Icon(
                        imageVector = Icons.Default.Tune,
                        contentDescription = "Select Quality",
                        tint = ElegantDarkAccentLilac,
                        modifier = Modifier.size(15.dp)
                    )
                }

                DropdownMenu(
                    expanded = showQualityMenu,
                    onDismissRequest = { showQualityMenu = false },
                    modifier = Modifier.background(ElegantDarkSurface)
                ) {
                    VideoQualityOption.values().forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = option.label,
                                    color = if (option == selectedQuality) ElegantDarkAccentLilac else ElegantDarkTextPrimary,
                                    fontWeight = if (option == selectedQuality) FontWeight.Bold else FontWeight.Normal
                                )
                            },
                            onClick = {
                                onSelectQuality(option)
                                showQualityMenu = false
                            }
                        )
                    }
                }
            }
        }

        // Recording Live Status Badge
        AnimatedVisibility(
            visible = isRecording,
            enter = fadeIn(tween(200)),
            exit = fadeOut(tween(200))
        ) {
            Box(
                modifier = Modifier
                    .padding(top = 8.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color.Black.copy(alpha = 0.7f))
                    .border(1.dp, ElegantDarkBorder, RoundedCornerShape(20.dp))
                    .padding(horizontal = 14.dp, vertical = 6.dp)
                    .testTag("recording_status_badge")
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Pulsing Coral/Red dot
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .alpha(dotAlpha)
                            .clip(CircleShape)
                            .background(
                                if (recordingStatus == RecordingStatus.PAUSED) Color(0xFFFFCC00)
                                else ElegantDarkCoral
                            )
                    )

                    Column(horizontalAlignment = Alignment.Start) {
                        Text(
                            text = if (recordingStatus == RecordingStatus.PAUSED) "PAUSED" else "RECORDING",
                            color = ElegantDarkTextSecondary,
                            fontSize = 9.sp,
                            fontWeight = FontWeight.Medium,
                            letterSpacing = 1.5.sp
                        )
                        Text(
                            text = formattedTime,
                            color = ElegantDarkTextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }
            }
        }
    }
}

