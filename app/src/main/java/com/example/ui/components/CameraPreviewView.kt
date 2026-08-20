package com.example.ui.components

import android.view.ScaleGestureDetector
import androidx.camera.view.PreviewView
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.viewinterop.AndroidView

@Composable
fun CameraPreviewContainer(
    onPreviewViewReady: (PreviewView) -> Unit,
    onTapFocus: (Offset, Int, Int) -> Unit,
    onPinchZoom: (Float) -> Unit,
    currentZoomRatio: Float,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current

    val previewView = remember {
        PreviewView(context).apply {
            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
            scaleType = PreviewView.ScaleType.FILL_CENTER
        }
    }

    val scaleDetector = remember {
        var accumulatedScale = currentZoomRatio
        ScaleGestureDetector(
            context,
            object : ScaleGestureDetector.SimpleOnScaleGestureListener() {
                override fun onScale(detector: ScaleGestureDetector): Boolean {
                    val scaleFactor = detector.scaleFactor
                    accumulatedScale *= scaleFactor
                    onPinchZoom(accumulatedScale)
                    return true
                }
            }
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onTapFocus(offset, previewView.width, previewView.height)
                }
            }
    ) {
        AndroidView(
            factory = {
                previewView.also {
                    onPreviewViewReady(it)
                }
            },
            modifier = Modifier.fillMaxSize()
        )
    }
}
