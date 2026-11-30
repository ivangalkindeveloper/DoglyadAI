package com.medical.doglyad.ai.module.scancamera

class ScanCameraStoppedState constructor() : ScanCameraStateInterface {
    override fun equals(
        other: Any?,
    ): Boolean = other is ScanCameraStoppedState

    override fun hashCode(): Int = javaClass.hashCode()
}
