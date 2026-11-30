package com.medical.doglyad.ai.module.scancamera

class ScanCameraCaptureLoadingState constructor() : ScanCameraStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is ScanCameraCaptureLoadingState

    override fun hashCode(): Int = javaClass.hashCode()
}
