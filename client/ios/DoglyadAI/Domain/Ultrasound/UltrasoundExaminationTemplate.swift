import DoglyadAIDatabase
import Foundation

struct UltrasoundExaminationTemplate: Codable, Identifiable, Equatable {
    var id: UUID = .init()
    let ultrasoundExaminationType: UltrasoundExaminationType
    let name: String
    let content: String

    init(
        id: UUID = UUID(),
        ultrasoundExaminationType: UltrasoundExaminationType,
        name: String,
        content: String,
    ) {
        self.id = id
        self.ultrasoundExaminationType = ultrasoundExaminationType
        self.name = name
        self.content = content
    }
}

extension UltrasoundExaminationTemplate {
    static func fromDB(
        db: UltrasoundExaminationTemplateDB,
        ultrasoundExaminationType: UltrasoundExaminationType,
    ) -> UltrasoundExaminationTemplate {
        UltrasoundExaminationTemplate(
            id: db.id,
            ultrasoundExaminationType: ultrasoundExaminationType,
            name: db.name,
            content: db.content,
        )
    }

    func toDB() -> UltrasoundExaminationTemplateDB {
        UltrasoundExaminationTemplateDB(
            id: id,
            ultrasoundExaminationTypeId: ultrasoundExaminationType.id,
            name: name,
            content: content,
        )
    }
}
