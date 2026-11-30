import AVFoundation
import Photos

protocol PermissionManagerProtocol: AnyObject {
    func isGranted(
        type: PermissionType,
    ) async -> Bool
}
