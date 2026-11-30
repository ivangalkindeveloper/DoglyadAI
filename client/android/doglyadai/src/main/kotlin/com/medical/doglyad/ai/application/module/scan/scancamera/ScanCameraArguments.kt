package com.medical.doglyad.ai.module.scancamera

import com.medical.doglyad.ai.camera.DCameraControllerInterface
import com.medical.doglyad.ai.domain.UltrasoundExaminationScanPhoto
import io.ivangalkindeveloper.router.RouteArgumentsProtocol

data class ScanCameraArguments
constructor(
    val cameraController: DCameraControllerInterface,
    val getPhotos:
        () -> List<UltrasoundExaminationScanPhoto>,
    val onPhotosUpdated:
        (List<UltrasoundExaminationScanPhoto>) -> Unit,
    val photoMaxCount: Int,
) : RouteArgumentsProtocol
