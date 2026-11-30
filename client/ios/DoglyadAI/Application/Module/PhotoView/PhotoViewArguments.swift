import Combine
import Router
import SwiftUI

final class PhotoViewArguments: RouteArgumentsProtocol {
    let getPhotos: () -> [UltrasoundExaminationScanPhoto]
    let getPhotoRemarks: () -> [UltrasoundExaminationPhotoRemarks]
    let observePhotoChanges: ((@escaping ([UltrasoundExaminationScanPhoto], [UltrasoundExaminationPhotoRemarks]) -> Void) -> AnyCancellable)?
    let initialPhotoID: UUID
    let subTitle: String?
    let onDelete: ((UltrasoundExaminationScanPhoto) -> Void)?

    init(
        getPhotos: @escaping () -> [UltrasoundExaminationScanPhoto],
        getPhotoRemarks: @escaping () -> [UltrasoundExaminationPhotoRemarks] = {
            []
        },
        observePhotoChanges: ((@escaping ([UltrasoundExaminationScanPhoto], [UltrasoundExaminationPhotoRemarks]) -> Void) -> AnyCancellable)? = nil,
        initialPhotoID: UUID,
        subTitle: String? = nil,
        onDelete: ((UltrasoundExaminationScanPhoto) -> Void)? = nil,
    ) {
        self.getPhotos = getPhotos
        self.getPhotoRemarks = getPhotoRemarks
        self.observePhotoChanges = observePhotoChanges
        self.initialPhotoID = initialPhotoID
        self.subTitle = subTitle
        self.onDelete = onDelete
    }
}
