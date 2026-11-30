import Foundation

struct UltrasoundExaminationTypeGroup: Codable, Identifiable, Equatable {
    let id: String
    let title: String
    let examinationTypes: [UltrasoundExaminationType]

    init(
        id: String,
        title: String,
        examinationTypes: [UltrasoundExaminationType],
    ) {
        self.id = id
        self.title = title
        self.examinationTypes = examinationTypes
    }

    var localizedTitle: LocalizedStringResource {
        LocalizedStringResource(
            stringLiteral: title,
        )
    }
}
