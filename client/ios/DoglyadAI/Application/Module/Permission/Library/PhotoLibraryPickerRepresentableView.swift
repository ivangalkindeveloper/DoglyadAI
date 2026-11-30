import PhotosUI
import SwiftUI

struct PhotoLibraryPickerRepresentableView: UIViewControllerRepresentable {
    private let selectionLimit: Int
    private let onComplete: ([UIImage], Bool) -> Void

    init(
        selectionLimit: Int,
        onComplete: @escaping ([UIImage], Bool) -> Void,
    ) {
        self.selectionLimit = selectionLimit
        self.onComplete = onComplete
    }

    func makeUIViewController(
        context: Context,
    ) -> PHPickerViewController {
        var configuration = PHPickerConfiguration()
        configuration.filter = .images
        configuration.selectionLimit = selectionLimit

        let controller = PHPickerViewController(
            configuration: configuration,
        )
        controller.delegate = context.coordinator
        return controller
    }

    func updateUIViewController(
        _: PHPickerViewController,
        context _: Context,
    ) {}

    func makeCoordinator() -> PhotoLibraryPickerCoordinator {
        PhotoLibraryPickerCoordinator(
            onComplete: onComplete,
        )
    }
}
