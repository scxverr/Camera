package com.example.ui

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.view.PreviewView
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.camera.RecordingStatus
import com.example.data.VideoItem
import com.example.ui.components.CameraPreviewContainer
import com.example.ui.components.CameraTopBar
import com.example.ui.components.FocusIndicator
import com.example.ui.components.GallerySheet
import com.example.ui.components.PermissionRequestView
import com.example.ui.components.RecordingControlBar
import com.example.ui.components.RuleOfThirdsGrid
import com.example.ui.components.VideoPlayerDialog
import com.example.ui.components.ZoomControlBar
import com.example.ui.theme.ElegantDarkBg
import com.example.ui.theme.ElegantDarkBorder
import com.example.ui.theme.ElegantDarkTextPrimary
import com.example.viewmodel.CameraViewModel

@Composable
fun CameraScreen(
    viewModel: CameraViewModel = viewModel()
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val uiState by viewModel.uiState.collectAsState()
    val recordedVideos by viewModel.recordedVideos.collectAsState()

    val snackbarHostState = remember { SnackbarHostState() }
    var previewViewRef by remember { mutableStateOf<PreviewView?>(null) }
    var focusPoint by remember { mutableStateOf<Offset?>(null) }
    var showGallerySheet by remember { mutableStateOf(false) }
    var selectedVideoForPlayback by remember { mutableStateOf<VideoItem?>(null) }

    // Permission handling
    val requiredPermissions = remember {
        arrayOf(
            Manifest.permission.CAMERA,
            Manifest.permission.RECORD_AUDIO
        )
    }

    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    var hasAudioPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.RECORD_AUDIO
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { permissions ->
        hasCameraPermission = permissions[Manifest.permission.CAMERA] == true
        hasAudioPermission = permissions[Manifest.permission.RECORD_AUDIO] == true
        if (hasCameraPermission && previewViewRef != null) {
            viewModel.bindCamera(lifecycleOwner, previewViewRef!!)
        }
    }

    LaunchedEffect(Unit) {
        if (!hasCameraPermission || !hasAudioPermission) {
            permissionLauncher.launch(requiredPermissions)
        }
    }

    // Bind camera once previewView and permission are available
    LaunchedEffect(previewViewRef, hasCameraPermission) {
        val pv = previewViewRef
        if (pv != null && hasCameraPermission) {
            viewModel.bindCamera(lifecycleOwner, pv)
        }
    }

    // Show user feedback messages
    LaunchedEffect(uiState.userMessage) {
        uiState.userMessage?.let { message ->
            snackbarHostState.showSnackbar(message)
            viewModel.clearUserMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = ElegantDarkBg
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(ElegantDarkBg)
        ) {
            if (!hasCameraPermission) {
                PermissionRequestView(
                    onRequestPermissions = {
                        permissionLauncher.launch(requiredPermissions)
                    }
                )
            } else {
                Column(
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Top Header Bar
                    CameraTopBar(
                        recordingStatus = uiState.recordingStatus,
                        formattedTime = uiState.formattedRecordingTime,
                        isTorchOn = uiState.isTorchOn,
                        isAudioEnabled = uiState.isAudioEnabled,
                        showGrid = uiState.showGrid,
                        selectedQuality = uiState.selectedQuality,
                        onToggleTorch = { viewModel.toggleTorch() },
                        onToggleAudio = { viewModel.toggleAudio() },
                        onToggleGrid = { viewModel.toggleGrid() },
                        onSelectQuality = { quality ->
                            previewViewRef?.let { pv ->
                                viewModel.setQuality(quality, lifecycleOwner, pv)
                            }
                        }
                    )

                    // Framed Viewfinder Container (rounded-[32dp] with subtle border)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .padding(horizontal = 12.dp, vertical = 4.dp)
                            .clip(RoundedCornerShape(32.dp))
                            .background(Color.Black)
                            .border(1.dp, ElegantDarkBorder, RoundedCornerShape(32.dp))
                    ) {
                        // Camera Viewfinder
                        CameraPreviewContainer(
                            onPreviewViewReady = { pv ->
                                previewViewRef = pv
                                viewModel.bindCamera(lifecycleOwner, pv)
                            },
                            onTapFocus = { offset, width, height ->
                                focusPoint = offset
                                viewModel.focusAt(offset.x, offset.y, width, height)
                            },
                            onPinchZoom = { zoomRatio ->
                                viewModel.setZoom(zoomRatio)
                            },
                            currentZoomRatio = uiState.zoomRatio
                        )

                        // Composition Grid
                        if (uiState.showGrid) {
                            RuleOfThirdsGrid()
                        }

                        // Top-left Viewfinder Quality/FPS Badge (from Elegant Dark Design)
                        Box(
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(16.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.45f))
                                .border(1.dp, Color.White.copy(alpha = 0.12f), CircleShape)
                                .padding(horizontal = 10.dp, vertical = 4.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = uiState.selectedQuality.label,
                                    color = ElegantDarkTextPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Box(
                                    modifier = Modifier
                                        .width(1.dp)
                                        .height(10.dp)
                                        .background(Color.White.copy(alpha = 0.2f))
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "30 FPS",
                                    color = ElegantDarkTextPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }

                        // Focus reticle animation
                        FocusIndicator(
                            focusPosition = focusPoint,
                            onAnimationEnd = { focusPoint = null }
                        )

                        // Floating Zoom selector inside the bottom of the viewfinder
                        ZoomControlBar(
                            currentZoom = uiState.zoomRatio,
                            minZoom = uiState.minZoomRatio,
                            maxZoom = uiState.maxZoomRatio,
                            onZoomChange = { zoom -> viewModel.setZoom(zoom) },
                            modifier = Modifier
                                .align(Alignment.BottomCenter)
                                .padding(bottom = 16.dp)
                        )
                    }

                    // Bottom Recording Controls Area
                    RecordingControlBar(
                        recordingStatus = uiState.recordingStatus,
                        recordedVideosCount = uiState.totalRecordedVideosCount,
                        lastThumbnailUri = uiState.recentRecordedThumbnail,
                        onRecordClick = {
                            if (uiState.recordingStatus == RecordingStatus.IDLE) {
                                viewModel.startRecording(context)
                            } else if (uiState.isRecording) {
                                viewModel.stopRecording()
                            }
                        },
                        onPauseResumeClick = {
                            if (uiState.recordingStatus == RecordingStatus.RECORDING) {
                                viewModel.pauseRecording()
                            } else if (uiState.recordingStatus == RecordingStatus.PAUSED) {
                                viewModel.resumeRecording()
                            }
                        },
                        onFlipCameraClick = {
                            previewViewRef?.let { pv ->
                                viewModel.toggleCameraFacing(lifecycleOwner, pv)
                            }
                        },
                        onOpenGalleryClick = {
                            showGallerySheet = true
                        },
                        modifier = Modifier.navigationBarsPadding()
                    )
                }

                // Gallery Modal Bottom Sheet
                if (showGallerySheet) {
                    GallerySheet(
                        videos = recordedVideos,
                        onDismiss = { showGallerySheet = false },
                        onPlayVideo = { video ->
                            selectedVideoForPlayback = video
                        },
                        onDeleteVideo = { video ->
                            viewModel.deleteVideo(video)
                        }
                    )
                }

                // In-App Video Playback Dialog
                selectedVideoForPlayback?.let { video ->
                    VideoPlayerDialog(
                        video = video,
                        onDismiss = { selectedVideoForPlayback = null },
                        onDelete = { v ->
                            viewModel.deleteVideo(v)
                            selectedVideoForPlayback = null
                        }
                    )
                }
            }
        }
    }
}

