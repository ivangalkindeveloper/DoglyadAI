import DoglyadAIDatabase
import Foundation

struct UltrasoundExaminationPhotoRemarks: Codable, Equatable, Sendable {
    let photoId: UUID
    let points: [UltrasoundExaminationPhotoRemarkPoint]

    init(
        photoId: UUID,
        points: [UltrasoundExaminationPhotoRemarkPoint],
    ) {
        self.photoId = photoId
        self.points = points
    }
}

extension UltrasoundExaminationPhotoRemarks {
    static func fromDB(
        db: UltrasoundExaminationPhotoRemarksDB,
    ) -> Self {
        Self(
            photoId: db.photoId,
            points: db.points.map {
                UltrasoundExaminationPhotoRemarkPoint.fromDB(
                    db: $0,
                )
            },
        )
    }

    func toDB() -> UltrasoundExaminationPhotoRemarksDB {
        UltrasoundExaminationPhotoRemarksDB(
            photoId: photoId,
            points: points.map {
                $0.toDB()
            },
        )
    }
}
