package com.medical.doglyad.ai.module.scancamera

import androidx.compose.runtime.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.R

@Composable
fun ScanCameraCaptureButtonView(
    isCapturing: Boolean,
) {
    val viewModel = LocalScanCameraViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (state) {
        is ScanCameraReadyState,
        is ScanCameraCaptureLoadingState ->
            DButton(
                image = R.drawable.camera,
                action = viewModel::onTapCapture,
                isLoading = isCapturing,
                isDisabled =
                    !isCapturing &&
                        !viewModel.isCaptureFrameReady,
                style = DButtonStyleType.primaryCircle,
                accessibilityIdentifier =
                    "scanCamera.capture",
            )
        else -> Unit
    }
}
