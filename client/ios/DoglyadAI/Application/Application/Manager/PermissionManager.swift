import AVFoundation
import Photos

final class PermissionManager: PermissionManagerProtocol {
    init() {}

    func isGranted(
        type: PermissionType,
    ) async -> Bool {
        switch type {
        case .camera:
            await AVCaptureDevice.requestAccess(
                for: .video,
            )

        case .microphone:
            await AVCaptureDevice.requestAccess(
                for: .audio,
            )

        case .photoLibrary:
            switch await PHPhotoLibrary.requestAuthorization(
                for: .readWrite,
            ) {
            case .authorized, .limited:
                true
            case .notDetermined, .restricted, .denied:
                false
            @unknown default:
                false
            }
        }
    }
}
