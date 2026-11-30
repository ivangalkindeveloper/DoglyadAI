import AVFoundation
import Combine
import CoreImage
import ImageIO
import UIKit

@MainActor
public final class DDeviceCameraController: DCameraControllerProtocol {
    @Published public private(set) var state: DCameraSessionState = .stopped
    private nonisolated let session = AVCaptureSession()
    private let previewLayer = AVCaptureVideoPreviewLayer()
    private nonisolated let output = AVCapturePhotoOutput()
    private var sessionID: UUID?
    private var captureDelegate: DPhotoCaptureDelegate?
    private var captureDelegates: [ObjectIdentifier: DPhotoCaptureDelegate] = [:]
    private var capturePhotoCompletion: ((Result<UIImage, Error>) -> Void)?
    private nonisolated let sessionQueue = DispatchQueue(
        label: "com.doglyad.camera.session",
        qos: .userInitiated,
    )

    init() {
        previewLayer.session = session
        previewLayer.videoGravity = .resizeAspectFill
    }

    public func startSession() {
        guard sessionID == nil else {
            return
        }
        let id = UUID()
        sessionID = id
        state = .loading
        sessionQueue.async { [weak self] in
            guard let self else {
                return
            }
            do {
                try Self.configure(
                    session: session,
                    output: output,
                )
                DPhotoCaptureDelegate.prepare()
                if !session.isRunning {
                    session.startRunning()
                }
                guard session.isRunning else {
                    throw SessionError.startFailed
                }
                Task { @MainActor in
                    guard self.sessionID == id else {
                        return
                    }
                    self.previewLayer.connection?.isEnabled = true
                    self.state = .running
                }
            } catch {
                Task { @MainActor in
                    guard self.sessionID == id else {
                        return
                    }
                    self.sessionID = nil
                    self.state = .failed(
                        error: error,
                    )
                }
            }
        }
    }

    public func stopSession() {
        sessionID = nil
        capturePhotoCompletion = nil
        captureDelegate = nil
        state = .stopped
        previewLayer.connection?.isEnabled = false
        sessionQueue.async { [weak self] in
            guard let self, session.isRunning else {
                return
            }
            session.stopRunning()
        }
    }

    public func takePhoto(
        cropRegion: DCameraCropRegion,
        completion: @escaping (Result<UIImage, Error>) -> Void,
    ) {
        guard case .running = state, let id = sessionID else {
            return
        }
        guard let previewConnection = previewLayer.connection else {
            completion(
                .failure(
                    SessionError.captureFailed,
                ),
            )
            return
        }
        let rotationAngle = previewConnection.videoRotationAngle
        let isMirrored = previewConnection.isVideoMirrored
        let delegate = DPhotoCaptureDelegate(
            cropRegion: cropRegion,
            sessionID: id,
        )
        delegate.controller = self
        captureDelegate = delegate
        captureDelegates[
            ObjectIdentifier(
                delegate,
            ),
        ] = delegate
        capturePhotoCompletion = completion
        state = .capturing
        sessionQueue.async { [weak self] in
            guard let self else {
                return
            }
            guard session.isRunning,
                  let connection = output.connection(
                      with: .video,
                  ),
                  connection.isActive,
                  connection.isEnabled,
                  connection.isVideoRotationAngleSupported(
                      rotationAngle,
                  )
            else {
                Task { @MainActor in
                    self.finishCapture(
                        delegate: delegate,
                        sessionID: id,
                        error: SessionError.captureFailed,
                    )
                }
                return
            }
            connection.videoRotationAngle = rotationAngle
            if connection.isVideoMirroringSupported {
                connection.automaticallyAdjustsVideoMirroring = false
                connection.isVideoMirrored = isMirrored
            }
            output.capturePhoto(
                with: Self.makeSettings(
                    output: output,
                ),
                delegate: delegate,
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

    private func handleCapture(
        result: Result<UIImage, Error>,
        delegate: DPhotoCaptureDelegate,
        sessionID: UUID,
    ) {
        guard self.sessionID == sessionID, captureDelegate === delegate else {
            return
        }
        let completion = capturePhotoCompletion
        capturePhotoCompletion = nil
        captureDelegate = nil
        state = .running
        completion?(
            result,
        )
    }

    private func finishCapture(
        delegate: DPhotoCaptureDelegate,
        sessionID: UUID,
        error: Error?,
    ) {
        captureDelegates.removeValue(
            forKey: ObjectIdentifier(
                delegate,
            ),
        )
        if let error {
            handleCapture(
                result: .failure(
                    error,
                ),
                delegate: delegate,
                sessionID: sessionID,
            )
        }
    }

    private nonisolated static func configure(
        session: AVCaptureSession,
        output: AVCapturePhotoOutput,
    ) throws {
        if !session.inputs.isEmpty {
            return
        }
        guard let device = AVCaptureDevice.default(
            .builtInWideAngleCamera,
            for: .video,
            position: .back,
        ) else {
            throw SessionError.unavailable
        }
        let input = try AVCaptureDeviceInput(
            device: device,
        )

        session.beginConfiguration()
        defer {
            session.commitConfiguration()
        }

        guard session.canAddInput(
            input,
        ),
            session.canAddOutput(
                output,
            )
        else {
            throw SessionError.configurationFailed
        }
        session.addInput(
            input,
        )
        session.addOutput(
            output,
        )

        if session.canSetSessionPreset(
            .hd1920x1080,
        ) {
            session.sessionPreset = .hd1920x1080
        }

        output.maxPhotoQualityPrioritization = .speed
        if output.isZeroShutterLagSupported {
            output.isZeroShutterLagEnabled = true
        }
        if output.isResponsiveCaptureSupported {
            output.isResponsiveCaptureEnabled = true
        }
        if output.isFastCapturePrioritizationSupported {
            output.isFastCapturePrioritizationEnabled = true
        }
    }

    private nonisolated static func makeSettings(
        output: AVCapturePhotoOutput,
    ) -> AVCapturePhotoSettings {
        let settings

            = if output.availablePhotoPixelFormatTypes.contains(
                kCVPixelFormatType_32BGRA,
            )
        {
            AVCapturePhotoSettings(
                format: [
                    kCVPixelBufferPixelFormatTypeKey as String: NSNumber(
                        value: kCVPixelFormatType_32BGRA,
                    ),
                ],
            )
        } else {
            AVCapturePhotoSettings()
        }

        settings.photoQualityPrioritization = .speed
        settings.flashMode = .off
        if output.isAutoRedEyeReductionSupported {
            settings.isAutoRedEyeReductionEnabled = false
        }

        return settings
    }

    private enum SessionError: Error {
        case unavailable
        case configurationFailed
        case startFailed
        case captureFailed
    }

    private final class DPhotoCaptureDelegate: NSObject, AVCapturePhotoCaptureDelegate, Sendable {
        @MainActor weak var controller: DDeviceCameraController?
        private let cropRegion: DCameraCropRegion
        private let sessionID: UUID
        private static let ciContext = CIContext(
            options: [.useSoftwareRenderer: false],
        )

        init(
            cropRegion: DCameraCropRegion,
            sessionID: UUID,
        ) {
            self.cropRegion = cropRegion
            self.sessionID = sessionID
            super.init()
        }

        static func prepare() {
            _ = ciContext
        }

        func photoOutput(
            _: AVCapturePhotoOutput,
            didFinishProcessingPhoto photo: AVCapturePhoto,
            error: Error?,
        ) {
            let result: Result<UIImage, Error> = if let error {
                .failure(
                    error,
                )
            } else if let image = makeImage(
                from: photo,
            ) {
                .success(
                    image,
                )
            } else {
                .failure(
                    SessionError.captureFailed,
                )
            }
            Task { @MainActor in
                self.controller?.handleCapture(
                    result: result,
                    delegate: self,
                    sessionID: self.sessionID,
                )
            }
        }

        func photoOutput(
            _: AVCapturePhotoOutput,
            didFinishCaptureFor _: AVCaptureResolvedPhotoSettings,
            error: Error?,
        ) {
            Task { @MainActor in
                self.controller?.finishCapture(
                    delegate: self,
                    sessionID: self.sessionID,
                    error: error,
                )
            }
        }

        private func makeImage(
            from photo: AVCapturePhoto,
        ) -> UIImage? {
            let orientation = (photo.metadata[
                kCGImagePropertyOrientation as String,
            ] as? UInt32)
                .flatMap(
                    CGImagePropertyOrientation.init,
                )
                ?? .up
            let rawImage: CIImage
            if let pixelBuffer = photo.pixelBuffer {
                rawImage = CIImage(
                    cvPixelBuffer: pixelBuffer,
                )
            } else {
                guard let data = photo.fileDataRepresentation(),
                      let image = CIImage(
                          data: data,
                          options: [.applyOrientationProperty: false],
                      )
                else {
                    return nil
                }
                rawImage = image
            }
            guard let cropped = DCameraPhotoCrop.crop(
                image: rawImage.oriented(
                    orientation,
                ),
                to: cropRegion,
            ),
                let cgImage = Self.ciContext.createCGImage(
                    cropped,
                    from: cropped.extent,
                )
            else {
                return nil
            }

            return UIImage(
                cgImage: cgImage,
            )
        }
    }
}
