import Combine
import CoreImage
import UIKit

@MainActor
public final class DSimulatorCameraController: DCameraControllerProtocol {
    @Published public private(set) var state: DCameraSessionState = .stopped
    private let previewLayer = CALayer()
    private var previewImage = SimulatorCameraImageFactory.makeImage(
        captureNumber: 0,
    )
    private var captureNumber = 0
    private var sessionID: UUID?
    private var captureTask: Task<Void, Never>?
    private let ciContext = CIContext()

    init() {
        previewLayer.contents = previewImage.cgImage
        previewLayer.contentsGravity = .resizeAspectFill
    }

    deinit {
        captureTask?.cancel()
    }

    public func startSession() {
        guard sessionID == nil else {
            return
        }
        sessionID = UUID()
        state = .running
    }

    public func stopSession() {
        sessionID = nil
        captureTask?.cancel()
        captureTask = nil
        state = .stopped
    }

    public func takePhoto(
        cropRegion: DCameraCropRegion,
        completion: @escaping (Result<UIImage, Error>) -> Void,
    ) {
        guard case .running = state, let id = sessionID else {
            return
        }
        state = .capturing
        captureNumber += 1
        let captureNumber = captureNumber
        captureTask = Task { @MainActor [weak self] in
            do {
                try await Task.sleep(
                    for: .milliseconds(
                        100,
                    ),
                )
            } catch {
                return
            }
            guard let self, !Task.isCancelled, sessionID == id else {
                return
            }
            let image = SimulatorCameraImageFactory.makeImage(
                captureNumber: captureNumber,
            )
            previewImage = image
            previewLayer.contents = image.cgImage
            captureTask = nil
            state = .running
            guard let source = CIImage(
                image: image,
            ),
                let cropped = DCameraPhotoCrop.crop(
                    image: source,
                    to: cropRegion,
                ),
                let cgImage = ciContext.createCGImage(
                    cropped,
                    from: cropped.extent,
                )
            else {
                completion(
                    .failure(
                        CocoaError(
                            .coderInvalidValue,
                        ),
                    ),
                )
                return
            }
            completion(
                .success(
                    UIImage(
                        cgImage: cgImage,
                    ),
                ),
            )
        }
    }

    public func makePreviewView() -> UIView {
        DCameraPreviewUIView(
            previewLayer: previewLayer,
        )
    }

    public func updatePreviewView(
        view: UIView,
    ) {
        view.setNeedsLayout()
    }
}
