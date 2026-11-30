package com.medical.doglyad.ai.module.scancamera

class ScanCameraReadyState constructor() : ScanCameraStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is ScanCameraReadyState

    override fun hashCode(): Int = javaClass.hashCode()
}
