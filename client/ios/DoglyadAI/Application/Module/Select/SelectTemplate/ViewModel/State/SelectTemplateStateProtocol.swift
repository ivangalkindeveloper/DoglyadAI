import Foundation

@MainActor
protocol SelectTemplateStateProtocol: AnyObject {
    var templates: [UltrasoundExaminationTemplate] {
        get
    }
    var currentTemplateID: UUID? {
        get
    }

    func copyWith(
        templates: [UltrasoundExaminationTemplate]?,
        currentTemplateID: UUID??,
    ) -> SelectTemplateContentState
}
