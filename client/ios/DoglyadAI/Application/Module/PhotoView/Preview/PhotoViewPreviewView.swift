#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    struct PhotoViewPreviewView: View {
        @EnvironmentObject private var container: DependencyContainer
        @EnvironmentObject private var router: DRouter
        private let photos: [UltrasoundExaminationScanPhoto]
        private var remarks: [UltrasoundExaminationPhotoRemarks] = []
        private var isDeletionAvailable: Bool = true

        init(
            photos: [UltrasoundExaminationScanPhoto],
            remarks: [UltrasoundExaminationPhotoRemarks] = [],
            isDeletionAvailable: Bool = true,
        ) {
            self.photos = photos
            self.remarks = remarks
            self.isDeletionAvailable = isDeletionAvailable
        }

        var body: some View {
            let model = PhotoViewViewModel(
                container: container,
                router: router,
                getSubscriptionStatus: {
                    ModulePreviewFactory.subscription
                },
                observeSubscriptionStatus: { _ in
                    AnyCancellable {}
                },
                onSubscriptionStatusUpdated: { _ in },
                getSettingsAI: {
                    container.initialSettingsAI
                },
                onRefreshSubscriptionStatus: {},
                arguments: PhotoViewArguments(
                    getPhotos: {
                        photos
                    },
                    getPhotoRemarks: {
                        remarks
                    },
                    initialPhotoID: photos.first?.id ?? UUID(),
                    subTitle: ModulePreviewFactory.examinationType.title,
                    onDelete: isDeletionAvailable ? { _ in } : nil,
                ),
            )

            model.preparePreview(
                state: model.state,
            )
            return PhotoViewScreenView(
                viewModel: model,
            )
        }
    }
#endif
