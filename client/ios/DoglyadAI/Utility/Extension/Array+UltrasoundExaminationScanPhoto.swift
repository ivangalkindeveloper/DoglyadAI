import DoglyadAIDatabase
import UIKit

extension [UltrasoundExaminationScanPhoto] {
    func toDraftDB() -> [UltrasoundExaminationDraftPhotoDB] {
        enumerated().compactMap { index, photo in
            photo.toDraftDB(
                position: index,
            )
        }
    }
}
