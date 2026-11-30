import Combine
import UIKit

@MainActor
public protocol DCameraControllerProtocol: AnyObject, ObservableObject {
    var state: DCameraSessionState {
        get
    }

    func startSession()

    func stopSession()

    func takePhoto(
        cropRegion: DCameraCropRegion,
        completion: @escaping (Result<UIImage, Error>) -> Void,
    )

    func makePreviewView() -> UIView

    func updatePreviewView(
        view: UIView,
    )
}
