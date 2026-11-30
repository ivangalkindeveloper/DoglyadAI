#if DEBUG
    import Combine
    import DoglyadAICamera
    import DoglyadAIUI
    import Router
    import SwiftUI

    struct ScanCameraPreviewView: View {
        @EnvironmentObject private var container: DependencyContainer
        @EnvironmentObject private var messager: DMessager
        @EnvironmentObject private var router: DRouter
        private let state: any ScanCameraStateProtocol
        private var photos: [UltrasoundExaminationScanPhoto]

        @MainActor
        init(
            state: any ScanCameraStateProtocol,
            photos: @autoclosure @MainActor () -> [UltrasoundExaminationScanPhoto] = ModulePreviewFactory.photos,
        ) {
            self.state = state
            self.photos = photos()
        }

        var body: some View {
            let model = ScanCameraViewModel(
                container: container,
                router: router,
                getSubscriptionStatus: {
                    ModulePreviewFactory.subscription
                },
                messager: messager,
                observeSubscriptionStatus: { _ in
                    AnyCancellable {}
                },
                onSubscriptionStatusUpdated: { _ in },
                getSettingsAI: {
                    container.initialSettingsAI
                },
                onRefreshSubscriptionStatus: {},
                arguments: ScanCameraArguments(
                    cameraController: DCameraControllerFactory.make(),
                    getPhotos: {
                        photos
                    },
                    onPhotosUpdated: { _ in },
                    photoMaxCount: 6,
                ),
            )

            model.preparePreview(
                state: state,
            )
            return ModuleBottomSheetPreviewView {
                ScanCameraBottomSheetView(
                    viewModel: model,
                )
            }
            .id(
                ObjectIdentifier(
                    state,
                ),
            )
        }
    }
#endif
