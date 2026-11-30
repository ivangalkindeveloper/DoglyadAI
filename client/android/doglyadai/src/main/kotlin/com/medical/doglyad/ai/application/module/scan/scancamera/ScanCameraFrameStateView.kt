package com.medical.doglyad.ai.module.scancamera

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun ScanCameraFrameStateView() {
    val viewModel = LocalScanCameraViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (state) {
        is ScanCameraPreparationLoadingState -> Unit
        else ->
            ScanCameraFrameView(
                viewModel::updateCaptureFrame,
            )
    }
}
