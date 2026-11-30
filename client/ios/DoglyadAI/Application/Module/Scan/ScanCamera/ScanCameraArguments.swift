import DoglyadAICamera
import Router
import SwiftUI

final class ScanCameraArguments: RouteArgumentsProtocol {
    let cameraController: DCameraControllerFactory.Controller
    let getPhotos: () -> [UltrasoundExaminationScanPhoto]
    let onPhotosUpdated: ([UltrasoundExaminationScanPhoto]) -> Void
    let photoMaxCount: Int

    init(
        cameraController: DCameraControllerFactory.Controller,
        getPhotos: @escaping () -> [UltrasoundExaminationScanPhoto],
        onPhotosUpdated: @escaping ([UltrasoundExaminationScanPhoto]) -> Void,
        photoMaxCount: Int,
    ) {
        self.cameraController = cameraController
        self.getPhotos = getPhotos
        self.onPhotosUpdated = onPhotosUpdated
        self.photoMaxCount = photoMaxCount
    }
}
