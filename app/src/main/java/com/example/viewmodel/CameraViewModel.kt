package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import androidx.camera.core.Camera
import androidx.camera.core.CameraControl
import androidx.camera.core.CameraInfo
import androidx.camera.core.CameraSelector
import androidx.camera.core.FocusMeteringAction
import androidx.camera.core.MeteringPoint
import androidx.camera.core.Preview
import androidx.camera.core.SurfaceOrientedMeteringPointFactory
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.video.FallbackStrategy
import androidx.camera.video.FileOutputOptions
import androidx.camera.video.Quality
import androidx.camera.video.QualitySelector
import androidx.camera.video.Recorder
import androidx.camera.video.Recording
import androidx.camera.video.VideoCapture
import androidx.camera.video.VideoRecordEvent
import androidx.camera.view.PreviewView
import androidx.core.content.ContextCompat
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.viewModelScope
import com.example.camera.CameraUiState
import com.example.camera.RecordingStatus
import com.example.camera.VideoQualityOption
import com.example.data.VideoItem
import com.example.data.VideoRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class CameraViewModel(application: Application) : AndroidViewModel(application) {

    private val repository = VideoRepository(application)

    private val _uiState = MutableStateFlow(CameraUiState())
    val uiState: StateFlow<CameraUiState> = _uiState.asStateFlow()

    private val _recordedVideos = MutableStateFlow<List<VideoItem>>(emptyList())
    val recordedVideos: StateFlow<List<VideoItem>> = _recordedVideos.asStateFlow()

    private var cameraProvider: ProcessCameraProvider? = null
    private var camera: Camera? = null
    private var videoCapture: VideoCapture<Recorder>? = null
    private var activeRecording: Recording? = null

    private var timerJob: Job? = null

    init {
        loadVideos()
    }

    fun loadVideos() {
        viewModelScope.launch {
            val videos = repository.getRecordedVideos()
            _recordedVideos.value = videos
            _uiState.update {
                it.copy(
                    totalRecordedVideosCount = videos.size,
                    recentRecordedThumbnail = videos.firstOrNull()?.uri
                )
            }
        }
    }

    fun bindCamera(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView
    ) {
        val context = getApplication<Application>()
        val cameraProviderFuture = ProcessCameraProvider.getInstance(context)

        cameraProviderFuture.addListener({
            try {
                cameraProvider = cameraProviderFuture.get()
                bindCameraUseCases(lifecycleOwner, previewView)
            } catch (e: Exception) {
                _uiState.update { it.copy(userMessage = "Camera initialization failed: ${e.localizedMessage}") }
            }
        }, ContextCompat.getMainExecutor(context))
    }

    private fun bindCameraUseCases(
        lifecycleOwner: LifecycleOwner,
        previewView: PreviewView
    ) {
        val provider = cameraProvider ?: return
        val currentLens = _uiState.value.lensFacing

        val cameraSelector = CameraSelector.Builder()
            .requireLensFacing(currentLens)
            .build()

        val preview = Preview.Builder().build().apply {
            setSurfaceProvider(previewView.surfaceProvider)
        }

        val qualitySelector = QualitySelector.from(
            _uiState.value.selectedQuality.quality,
            FallbackStrategy.lowerQualityOrHigherThan(Quality.SD)
        )

        val recorder = Recorder.Builder()
            .setQualitySelector(qualitySelector)
            .build()

        videoCapture = VideoCapture.withOutput(recorder)

        try {
            provider.unbindAll()
            camera = provider.bindToLifecycle(
                lifecycleOwner,
                cameraSelector,
                preview,
                videoCapture
            )

            camera?.cameraInfo?.zoomState?.observe(lifecycleOwner) { zoomState ->
                _uiState.update {
                    it.copy(
                        zoomRatio = zoomState.zoomRatio,
                        minZoomRatio = zoomState.minZoomRatio,
                        maxZoomRatio = zoomState.maxZoomRatio
                    )
                }
            }

            // Sync torch
            camera?.cameraControl?.enableTorch(_uiState.value.isTorchOn)

        } catch (e: Exception) {
            _uiState.update { it.copy(userMessage = "Error binding camera: ${e.localizedMessage}") }
        }
    }

    fun toggleCameraFacing(lifecycleOwner: LifecycleOwner, previewView: PreviewView) {
        if (_uiState.value.isRecording) {
            _uiState.update { it.copy(userMessage = "Cannot switch camera while recording") }
            return
        }

        val newLens = if (_uiState.value.lensFacing == CameraSelector.LENS_FACING_BACK) {
            CameraSelector.LENS_FACING_FRONT
        } else {
            CameraSelector.LENS_FACING_BACK
        }

        _uiState.update {
            it.copy(
                lensFacing = newLens,
                isTorchOn = false // reset torch on camera switch
            )
        }
        bindCameraUseCases(lifecycleOwner, previewView)
    }

    fun setQuality(quality: VideoQualityOption, lifecycleOwner: LifecycleOwner, previewView: PreviewView) {
        if (_uiState.value.isRecording) {
            _uiState.update { it.copy(userMessage = "Cannot change quality while recording") }
            return
        }
        _uiState.update { it.copy(selectedQuality = quality) }
        bindCameraUseCases(lifecycleOwner, previewView)
    }

    fun toggleTorch() {
        val currentTorch = _uiState.value.isTorchOn
        val newTorch = !currentTorch
        if (camera?.cameraInfo?.hasFlashUnit() == true) {
            camera?.cameraControl?.enableTorch(newTorch)
            _uiState.update { it.copy(isTorchOn = newTorch) }
        } else {
            _uiState.update { it.copy(userMessage = "Flash/Torch not available on this camera") }
        }
    }

    fun toggleAudio() {
        _uiState.update { it.copy(isAudioEnabled = !it.isAudioEnabled) }
    }

    fun toggleGrid() {
        _uiState.update { it.copy(showGrid = !it.showGrid) }
    }

    fun setZoom(zoomRatio: Float) {
        val clampedZoom = zoomRatio.coerceIn(_uiState.value.minZoomRatio, _uiState.value.maxZoomRatio)
        camera?.cameraControl?.setZoomRatio(clampedZoom)
        _uiState.update { it.copy(zoomRatio = clampedZoom) }
    }

    fun focusAt(x: Float, y: Float, width: Int, height: Int) {
        if (width <= 0 || height <= 0) return
        val factory = SurfaceOrientedMeteringPointFactory(width.toFloat(), height.toFloat())
        val point: MeteringPoint = factory.createPoint(x, y)
        val action = FocusMeteringAction.Builder(point, FocusMeteringAction.FLAG_AF or FocusMeteringAction.FLAG_AE)
            .setAutoCancelDuration(3, java.util.concurrent.TimeUnit.SECONDS)
            .build()
        camera?.cameraControl?.startFocusAndMetering(action)
    }

    fun startRecording(context: Context) {
        val capture = videoCapture ?: run {
            _uiState.update { it.copy(userMessage = "Video capture not ready") }
            return
        }

        if (_uiState.value.recordingStatus != RecordingStatus.IDLE) return

        val videosDir = File(context.getExternalFilesDir(null), "Videos").apply {
            if (!exists()) mkdirs()
        }

        val timeStamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(Date())
        val videoFile = File(videosDir, "REC_$timeStamp.mp4")
        val outputOptions = FileOutputOptions.Builder(videoFile).build()

        val hasAudioPermission = ContextCompat.checkSelfPermission(
            context,
            android.Manifest.permission.RECORD_AUDIO
        ) == PackageManager.PERMISSION_GRANTED

        var pendingRecording = capture.output.prepareRecording(context, outputOptions)

        if (hasAudioPermission && _uiState.value.isAudioEnabled) {
            try {
                pendingRecording = pendingRecording.withAudioEnabled()
            } catch (e: SecurityException) {
                // Audio permission wasn't granted or failed
            }
        }

        _uiState.update {
            it.copy(
                recordingStatus = RecordingStatus.STARTING,
                recordingDurationSec = 0L
            )
        }

        activeRecording = pendingRecording.start(ContextCompat.getMainExecutor(context)) { recordEvent ->
            when (recordEvent) {
                is VideoRecordEvent.Start -> {
                    _uiState.update { it.copy(recordingStatus = RecordingStatus.RECORDING) }
                    startTimer()
                }

                is VideoRecordEvent.Pause -> {
                    _uiState.update { it.copy(recordingStatus = RecordingStatus.PAUSED) }
                    pauseTimer()
                }

                is VideoRecordEvent.Resume -> {
                    _uiState.update { it.copy(recordingStatus = RecordingStatus.RECORDING) }
                    resumeTimer()
                }

                is VideoRecordEvent.Finalize -> {
                    stopTimer()
                    if (!recordEvent.hasError()) {
                        val savedUri = Uri.fromFile(videoFile)
                        _uiState.update {
                            it.copy(
                                recordingStatus = RecordingStatus.IDLE,
                                lastRecordedUri = savedUri,
                                recentRecordedThumbnail = savedUri,
                                userMessage = "Video saved: ${videoFile.name}"
                            )
                        }
                        loadVideos()
                    } else {
                        _uiState.update {
                            it.copy(
                                recordingStatus = RecordingStatus.IDLE,
                                userMessage = "Recording stopped: ${recordEvent.cause?.localizedMessage ?: "Unknown error"}"
                            )
                        }
                    }
                    activeRecording = null
                }
            }
        }
    }

    fun pauseRecording() {
        activeRecording?.pause()
    }

    fun resumeRecording() {
        activeRecording?.resume()
    }

    fun stopRecording() {
        if (_uiState.value.isRecording) {
            _uiState.update { it.copy(recordingStatus = RecordingStatus.STOPPING) }
            activeRecording?.stop()
        }
    }

    private fun startTimer() {
        timerJob?.cancel()
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _uiState.update { it.copy(recordingDurationSec = it.recordingDurationSec + 1) }
            }
        }
    }

    private fun pauseTimer() {
        timerJob?.cancel()
    }

    private fun resumeTimer() {
        startTimer()
    }

    private fun stopTimer() {
        timerJob?.cancel()
        timerJob = null
    }

    fun deleteVideo(video: VideoItem) {
        viewModelScope.launch {
            val success = repository.deleteVideo(video)
            if (success) {
                _uiState.update { it.copy(userMessage = "Video deleted") }
                loadVideos()
            } else {
                _uiState.update { it.copy(userMessage = "Failed to delete video") }
            }
        }
    }

    fun clearUserMessage() {
        _uiState.update { it.copy(userMessage = null) }
    }

    override fun onCleared() {
        super.onCleared()
        stopTimer()
        activeRecording?.stop()
        activeRecording = null
        cameraProvider?.unbindAll()
    }
}
