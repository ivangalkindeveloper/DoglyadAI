import DoglyadAIDatabase
import Foundation
import UIKit

struct UltrasoundExaminationDraft {
    let form: UltrasoundExaminationDraftForm
    let photos: [UltrasoundExaminationScanPhoto]

    init(
        form: UltrasoundExaminationDraftForm,
        photos: [UltrasoundExaminationScanPhoto],
    ) {
        self.form = form
        self.photos = photos
    }
}

extension UltrasoundExaminationDraft {
    static func fromDB(
        db: UltrasoundExaminationDraftDB,
    ) -> UltrasoundExaminationDraft {
        UltrasoundExaminationDraft(
            form: UltrasoundExaminationDraftForm.fromDB(
                db: db,
            ),
            photos: db.photos
                .sorted {
                    $0.position < $1.position
                }
                .compactMap {
                    UltrasoundExaminationScanPhoto.fromDraftDB(
                        db: $0,
                    )
                },
        )
    }
}
