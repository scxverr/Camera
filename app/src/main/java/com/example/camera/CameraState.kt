package com.example.camera

import android.net.Uri
import androidx.camera.core.CameraSelector
import androidx.camera.video.Quality

enum class RecordingStatus {
    IDLE,
    STARTING,
    RECORDING,
    PAUSED,
    STOPPING
}

enum class VideoQualityOption(val label: String, val quality: Quality) {
    UHD_4K("4K UHD", Quality.UHD),
    FHD_1080P("1080p FHD", Quality.FHD),
    HD_720P("720p HD", Quality.HD),
    SD_480P("480p SD", Quality.SD)
}

data class CameraUiState(
    val recordingStatus: RecordingStatus = RecordingStatus.IDLE,
    val recordingDurationSec: Long = 0L,
    val lensFacing: Int = CameraSelector.LENS_FACING_BACK,
    val isTorchOn: Boolean = false,
    val isAudioEnabled: Boolean = true,
    val selectedQuality: VideoQualityOption = VideoQualityOption.FHD_1080P,
    val zoomRatio: Float = 1.0f,
    val minZoomRatio: Float = 1.0f,
    val maxZoomRatio: Float = 5.0f,
    val showGrid: Boolean = false,
    val lastRecordedUri: Uri? = null,
    val recentRecordedThumbnail: Uri? = null,
    val totalRecordedVideosCount: Int = 0,
    val userMessage: String? = null
) {
    val isRecording: Boolean
        get() = recordingStatus == RecordingStatus.RECORDING || recordingStatus == RecordingStatus.PAUSED

    val formattedRecordingTime: String
        get() {
            val hours = recordingDurationSec / 3600
            val minutes = (recordingDurationSec % 3600) / 60
            val seconds = recordingDurationSec % 60
            return if (hours > 0) {
                String.format("%02d:%02d:%02d", hours, minutes, seconds)
            } else {
                String.format("%02d:%02d", minutes, seconds)
            }
        }
}
