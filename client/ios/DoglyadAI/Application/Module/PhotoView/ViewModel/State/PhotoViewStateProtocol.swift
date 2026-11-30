import Foundation

@MainActor
protocol PhotoViewStateProtocol: AnyObject {
    var photos: [UltrasoundExaminationScanPhoto] {
        get
    }
    var photoRemarks: [UltrasoundExaminationPhotoRemarks] {
        get
    }
    var selectedPhotoID: UUID {
        get
    }
    var isRemarksVisible: Bool {
        get
    }
    var currentPage: Int {
        get
    }

    func copyWith(
        photos: [UltrasoundExaminationScanPhoto]?,
        photoRemarks: [UltrasoundExaminationPhotoRemarks]?,
        selectedPhotoID: UUID?,
        isRemarksVisible: Bool?,
    ) -> PhotoViewInitialState
}
