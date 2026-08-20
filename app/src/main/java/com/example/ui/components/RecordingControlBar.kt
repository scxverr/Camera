package com.example.ui.components

import android.net.Uri
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.VideoLibrary
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.camera.RecordingStatus
import com.example.ui.theme.ElegantDarkAccentLilac
import com.example.ui.theme.ElegantDarkAccentRed
import com.example.ui.theme.ElegantDarkCoral
import com.example.ui.theme.ElegantDarkSurfaceVariant
import com.example.ui.theme.ElegantDarkTextMuted
import com.example.ui.theme.ElegantDarkTextPrimary
import com.example.ui.theme.ElegantDarkTextSecondary

@Composable
fun RecordingControlBar(
    recordingStatus: RecordingStatus,
    recordedVideosCount: Int,
    lastThumbnailUri: Uri?,
    onRecordClick: () -> Unit,
    onPauseResumeClick: () -> Unit,
    onFlipCameraClick: () -> Unit,
    onOpenGalleryClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val isRecording = recordingStatus == RecordingStatus.RECORDING || recordingStatus == RecordingStatus.PAUSED
    val isBusy = recordingStatus == RecordingStatus.STARTING || recordingStatus == RecordingStatus.STOPPING

    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 1.0f,
        targetValue = 1.08f,
        animationSpec = infiniteRepeatable(
            animation = tween(800),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(bottom = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Mode Selector Bar (PHOTO, VIDEO, CINEMATIC)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PHOTO",
                color = ElegantDarkTextMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )

            // Selected VIDEO Mode with active indicator dot
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Text(
                    text = "VIDEO",
                    color = ElegantDarkAccentLilac,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                Box(
                    modifier = Modifier
                        .size(4.dp)
                        .clip(CircleShape)
                        .background(ElegantDarkAccentLilac)
                )
            }

            Text(
                text = "CINEMATIC",
                color = ElegantDarkTextMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 1.sp,
                modifier = Modifier.padding(horizontal = 16.dp)
            )
        }

        // Primary Action Controls Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 32.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Left Action: Pause/Resume if recording, or Gallery if idle
            Box(
                modifier = Modifier.size(52.dp),
                contentAlignment = Alignment.Center
            ) {
                if (isRecording) {
                    IconButton(
                        onClick = onPauseResumeClick,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ElegantDarkSurfaceVariant)
                            .border(1.5.dp, Color.White.copy(alpha = 0.15f), CircleShape)
                            .testTag("pause_resume_button")
                    ) {
                        Icon(
                            imageVector = if (recordingStatus == RecordingStatus.RECORDING) Icons.Default.Pause else Icons.Default.PlayArrow,
                            contentDescription = if (recordingStatus == RecordingStatus.RECORDING) "Pause Recording" else "Resume Recording",
                            tint = ElegantDarkTextPrimary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                } else {
                    IconButton(
                        onClick = onOpenGalleryClick,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(ElegantDarkSurfaceVariant)
                            .border(1.5.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                            .testTag("gallery_button")
                    ) {
                        BadgedBox(
                            badge = {
                                if (recordedVideosCount > 0) {
                                    Badge(
                                        containerColor = ElegantDarkAccentRed,
                                        contentColor = Color.White
                                    ) {
                                        Text(
                                            text = "$recordedVideosCount",
                                            fontSize = 9.sp
                                        )
                                    }
                                }
                            }
                        ) {
                            Icon(
                                imageVector = Icons.Default.VideoLibrary,
                                contentDescription = "View Recordings",
                                tint = ElegantDarkTextPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }
                }
            }

            // Center Action: Main Record Shutter Button matching HTML styling
            Box(
                modifier = Modifier
                    .size(80.dp)
                    .testTag("record_shutter_button"),
                contentAlignment = Alignment.Center
            ) {
                // Outer ring
                val outerRingModifier = if (recordingStatus == RecordingStatus.RECORDING) {
                    Modifier
                        .size(76.dp)
                        .scale(pulseScale)
                        .border(3.5.dp, ElegantDarkCoral.copy(alpha = 0.9f), CircleShape)
                } else {
                    Modifier
                        .size(76.dp)
                        .border(3.5.dp, Color.White.copy(alpha = 0.25f), CircleShape)
                }

                Box(modifier = outerRingModifier)

                if (isBusy) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(40.dp),
                        color = ElegantDarkAccentRed,
                        strokeWidth = 3.dp
                    )
                } else {
                    // White middle ring base
                    Box(
                        modifier = Modifier
                            .size(62.dp)
                            .clip(CircleShape)
                            .background(Color.White)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = onRecordClick
                            ),
                        contentAlignment = Alignment.Center
                    ) {
                        // Inner Red trigger indicator
                        val innerShapeCorner by animateDpAsState(
                            targetValue = if (isRecording) 4.dp else 26.dp,
                            animationSpec = tween(250),
                            label = "corner_anim"
                        )
                        val innerSize by animateDpAsState(
                            targetValue = if (isRecording) 24.dp else 52.dp,
                            animationSpec = tween(250),
                            label = "size_anim"
                        )

                        Box(
                            modifier = Modifier
                                .size(innerSize)
                                .clip(RoundedCornerShape(innerShapeCorner))
                                .background(ElegantDarkAccentRed)
                        )
                    }
                }
            }

            // Right Action: Flip Camera Facing
            Box(
                modifier = Modifier.size(52.dp),
                contentAlignment = Alignment.Center
            ) {
                IconButton(
                    onClick = onFlipCameraClick,
                    enabled = !isRecording && !isBusy,
                    modifier = Modifier
                        .size(48.dp)
                        .clip(CircleShape)
                        .background(ElegantDarkSurfaceVariant.copy(alpha = if (isRecording) 0.35f else 1f))
                        .border(
                            1.5.dp,
                            Color.White.copy(alpha = if (isRecording) 0.05f else 0.12f),
                            CircleShape
                        )
                        .testTag("flip_camera_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.FlipCameraAndroid,
                        contentDescription = "Switch Camera",
                        tint = if (isRecording) ElegantDarkTextMuted else ElegantDarkTextPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Home indicator bar at the bottom
        Box(
            modifier = Modifier
                .width(128.dp)
                .height(4.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(Color.White.copy(alpha = 0.2f))
        )
    }
}

