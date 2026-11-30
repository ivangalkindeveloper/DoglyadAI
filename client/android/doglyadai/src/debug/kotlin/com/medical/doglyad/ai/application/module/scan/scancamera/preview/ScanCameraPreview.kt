package com.medical.doglyad.ai.module.scancamera

import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.medical.doglyad.ai.speech.*
import com.medical.doglyad.ai.utility.mock.*

@Preview(
    name =
        "01 ScanCameraPreparationLoadingState PreparingCamera",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ScanCameraPreview01() {
    ScanCameraPreviewView(
        ScanCameraPreparationLoadingState(),
    )
}

@Preview(
    name = "02 ScanCameraReadyState CameraReady",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ScanCameraPreview02() {
    ScanCameraPreviewView(
        ScanCameraReadyState(),
    )
}

@Preview(
    name = "03 ScanCameraCaptureLoadingState CapturingPhoto",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ScanCameraPreview03() {
    ScanCameraPreviewView(
        ScanCameraCaptureLoadingState(),
    )
}

@Preview(
    name = "04 ScanCameraStoppedState CameraStopped",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ScanCameraPreview04() {
    ScanCameraPreviewView(
        ScanCameraStoppedState(),
    )
}

@Preview(
    name = "05 ScanCameraReadyState MultiplePhotos",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ScanCameraPreview05() {
    ScanCameraPreviewView(
        ScanCameraReadyState(),
        photoCount = 3,
    )
}

@Preview(
    name = "06 ScanCameraReadyState PhotoLimitReached",
    locale = "ru",
    showSystemUi = true,
)
@Composable
fun ScanCameraPreview06() {
    ScanCameraPreviewView(
        ScanCameraReadyState(),
        photoCount = 6,
    )
}
