import Foundation
import SwiftData

@Model
public final class UltrasoundExaminationPhotoRemarksDB {
    public var photoId: UUID
    @Relationship(
        deleteRule: .cascade,
    ) public var points: [UltrasoundExaminationPhotoRemarkPointDB] = []

    public init(
        photoId: UUID,
        points: [UltrasoundExaminationPhotoRemarkPointDB],
    ) {
        self.photoId = photoId
        self.points = points
    }
}
