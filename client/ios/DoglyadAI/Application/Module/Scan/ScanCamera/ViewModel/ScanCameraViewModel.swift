import Combine
import DoglyadAICamera
import DoglyadAIUI
import Foundation
import Handler
import NestedObservableObject
import Router
import SwiftUI

@MainActor
final class ScanCameraViewModel: DModuleViewModel<any ScanCameraStateProtocol> {
    @NestedObservableObject var cameraController: DCameraControllerFactory.Controller
    @Published var photos: [UltrasoundExaminationScanPhoto]
    @Published private var captureFrame: CGRect = .zero
    @Published private var previewFrame: CGRect = .zero
    let photoMaxCount: Int
    private let messager: DMessager?
    private let arguments: ScanCameraArguments
    private var cameraObservation: AnyCancellable?

    init(
        container: DependencyContainer,
        router: DRouter,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        messager: DMessager? = nil,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
        arguments: ScanCameraArguments,
    ) {
        _cameraController = NestedObservableObject(
            wrappedValue: arguments.cameraController,
        )
        photos = arguments.getPhotos()
        photoMaxCount = arguments.photoMaxCount
        self.messager = messager
        self.arguments = arguments

        super.init(
            state: ScanCameraPreparationLoadingState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .bottomSheet(
                .scanCamera,
            ),
        )
        _ = cameraController
    }

    var isCaptureFrameReady: Bool {
        !captureFrame.isEmpty && !previewFrame.isEmpty && previewFrame.contains(
            captureFrame,
        )
    }

    override func onDisappear() {
        super.onDisappear()
        cancelCamera()
        emit(
            newState: ScanCameraStoppedState(),
        )
    }

    func onCameraAppear() {
        #if DEBUG
            guard !isPreviewSnapshot else {
                return
            }
        #endif
        guard cameraObservation == nil else {
            return
        }
        observeCamera()
        cameraController.startSession()
        refreshCameraState()
    }

    func updateCaptureFrame(
        frame: CGRect,
    ) {
        captureFrame = frame
    }

    func updatePreviewFrame(
        frame: CGRect,
    ) {
        previewFrame = frame
    }

    func onTapPhoto(
        photo: UltrasoundExaminationScanPhoto,
    ) {
        guard cameraObservation != nil else {
            return
        }
        let getPhotos = arguments.getPhotos
        let onPhotosUpdated = arguments.onPhotosUpdated
        cancelCamera()
        coordinator.dismissSheet()
        coordinator.screen(
            screen: .photoView,
            arguments: PhotoViewArguments(
                getPhotos: getPhotos,
                initialPhotoID: photo.id,
                onDelete: { photo in
                    var updatedPhotos = getPhotos()
                    updatedPhotos.removeAll {
                        $0.id == photo.id
                    }
                    onPhotosUpdated(
                        updatedPhotos,
                    )
                },
            ),
        )
    }

    func onTapCapture() {
        guard let observation = cameraObservation else {
            return
        }
        switch state {
        case _ as ScanCameraReadyState: break
        default: return
        }
        guard isCaptureFrameReady, photos.count < photoMaxCount else {
            return
        }
        emit(
            newState: ScanCameraCaptureLoadingState(),
        )

        analytics.buttonTapped(
            button: .scanCapture,
            parameters: AnalyticsParameters(
                values: [
                    .itemCount: .int(
                        photos.count,
                    ),
                ],
            ),
        )
        let cropRegion = DCameraCropRegion(
            rect: captureFrame.offsetBy(
                dx: -previewFrame.minX,
                dy: -previewFrame.minY,
            ),
            previewSize: previewFrame.size,
        )
        cameraController.takePhoto(
            cropRegion: cropRegion,
        ) { [weak self, weak observation] result in
            guard let self, let observation, cameraObservation === observation else {
                return
            }
            switch result {
            case let .success(
                image,
            ):
                onCapture(
                    image: image,
                )
            case .failure:
                emit(
                    newState: ScanCameraReadyState(),
                )
                refreshCameraState()
                messager?.showUnknownError(
                    l10n: l10n,
                )
            }
        }
    }

    func onTapDeletePhoto(
        photo: UltrasoundExaminationScanPhoto,
    ) {
        guard let index = photos.firstIndex(
            of: photo,
        ) else {
            return
        }

        analytics.buttonTapped(
            button: .scanDeletePhoto,
            parameters: AnalyticsParameters(
                values: [
                    .itemCount: .int(
                        photos.count,
                    ),
                ],
            ),
        )
        var updatedPhotos = photos
        updatedPhotos.remove(
            at: index,
        )
        updatePhotos(
            photos: updatedPhotos,
        )
    }

    private func cancelCamera() {
        cancelOperationTask()
        cameraObservation?.cancel()
        cameraObservation = nil
        cameraController.stopSession()
    }

    private func onCapture(
        image: UIImage,
    ) {
        guard let observation = cameraObservation else {
            return
        }
        guard photos.count < photoMaxCount else {
            return
        }
        emit(
            newState: ScanCameraCaptureLoadingState(),
        )
        operationTask = Task { [weak self] in
            let photo = await UltrasoundExaminationScanPhoto.make(
                image: image,
            )
            guard let self, !Task.isCancelled, cameraObservation === observation,
                  photos.count < self.photoMaxCount
            else {
                return
            }

            var updatedPhotos = photos
            updatedPhotos.append(
                photo,
            )
            updatePhotos(
                photos: updatedPhotos,
            )

            emit(
                newState: ScanCameraReadyState(),
            )
            refreshCameraState()
            if photos.count >= photoMaxCount {
                cancelCamera()
                coordinator.dismissSheet()
            }
        }
    }

    private func updatePhotos(
        photos: [UltrasoundExaminationScanPhoto],
    ) {
        animate {
            self.photos = photos
            arguments.onPhotosUpdated(
                photos,
            )
        }
    }

    private func observeCamera() {
        cameraObservation = cameraController.$state.sink { [weak self] snapshot in
            guard let observation = self?.cameraObservation else {
                return
            }
            Task { @MainActor [weak self, weak observation] in
                guard let self, let observation, cameraObservation === observation else {
                    return
                }
                if case .failed = snapshot {
                    messager?.showUnknownError(
                        l10n: l10n,
                    )
                }
                refreshCameraState()
            }
        }
    }

    private func refreshCameraState() {
        guard cameraObservation != nil else {
            return
        }
        switch state {
        case _ as ScanCameraCaptureLoadingState: return
        default: break
        }

        guard photos.count < photoMaxCount else {
            emit(
                newState: ScanCameraReadyState(),
            )
            return
        }
        switch cameraController.state {
        case .loading:
            emit(
                newState: ScanCameraPreparationLoadingState(),
            )
        case .running:
            emit(
                newState: ScanCameraReadyState(),
            )
        case .capturing:
            emit(
                newState: ScanCameraCaptureLoadingState(),
            )
        case .stopped, .failed:
            emit(
                newState: ScanCameraStoppedState(),
            )
        }
    }
}
