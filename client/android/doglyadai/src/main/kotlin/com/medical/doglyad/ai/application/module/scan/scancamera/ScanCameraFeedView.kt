package com.medical.doglyad.ai.module.scancamera

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.layout.*
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.camera.DCameraView
import com.medical.doglyad.ai.ui.*

@Composable
fun ScanCameraFeedView() {
    val viewModel = LocalScanCameraViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()

    DAnimatedContent(
        state = state,
        animation = viewModel.animation,
        modifier = Modifier.fillMaxSize(),
        contentKey = {
            it is ScanCameraPreparationLoadingState
        },
    ) { snapshot ->
        when (snapshot) {
            is ScanCameraPreparationLoadingState ->
                Box(
                    Modifier.fillMaxSize()
                        .background(
                            DTheme.current.color
                                .grayscaleBackground,
                        )
                        .dShimmer(
                            cornerRadius = 0.dp,
                        ),
                )
            else ->
                DCameraView(
                    viewModel.cameraController,
                    Modifier.fillMaxSize().onGloballyPositioned {
                        viewModel.updatePreviewFrame(
                            it.boundsInWindow(),
                        )
                    },
                )
        }
    }
}
