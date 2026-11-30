import Foundation

struct SelectUltrasoundExaminationTypeItem: Identifiable {
    let id: String
    let type: UltrasoundExaminationType

    init(
        id: String,
        type: UltrasoundExaminationType,
    ) {
        self.id = id
        self.type = type
    }
}
