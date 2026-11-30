import Foundation

@MainActor
final class SelectTemplateContentState: SelectTemplateStateProtocol, @MainActor Equatable {
    let templates: [UltrasoundExaminationTemplate]
    let currentTemplateID: UUID?

    init(
        templates: [UltrasoundExaminationTemplate] = [],
        currentTemplateID: UUID? = nil,
    ) {
        self.templates = templates
        self.currentTemplateID = currentTemplateID
    }

    func copyWith(
        templates: [UltrasoundExaminationTemplate]? = nil,
        currentTemplateID: UUID?? = nil,
    ) -> SelectTemplateContentState {
        SelectTemplateContentState(
            templates: templates ?? self.templates,
            currentTemplateID: currentTemplateID ?? self.currentTemplateID,
        )
    }

    static func == (
        lhs: SelectTemplateContentState,
        rhs: SelectTemplateContentState,
    ) -> Bool {
        lhs.templates == rhs.templates && lhs.currentTemplateID == rhs.currentTemplateID
    }
}
