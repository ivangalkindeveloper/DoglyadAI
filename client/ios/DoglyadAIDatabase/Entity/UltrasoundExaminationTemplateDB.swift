import Foundation
import SwiftData

@Model
public final class UltrasoundExaminationTemplateDB {
    public var id: UUID
    public var ultrasoundExaminationTypeId: String
    public var name: String
    public var content: String

    public init(
        id: UUID,
        ultrasoundExaminationTypeId: String,
        name: String,
        content: String,
    ) {
        self.id = id
        self.ultrasoundExaminationTypeId = ultrasoundExaminationTypeId
        self.name = name
        self.content = content
    }
}
