package com.medical.doglyad.ai.module.scancamera

class ScanCameraPreparationLoadingState constructor() : ScanCameraStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is ScanCameraPreparationLoadingState

    override fun hashCode(): Int = javaClass.hashCode()
}
