import Foundation

@MainActor
final class TemplateListContentState: TemplateListStateProtocol, @MainActor Equatable {
    let templates: [UltrasoundExaminationTemplate]

    init(
        templates: [UltrasoundExaminationTemplate],
    ) {
        self.templates = templates
    }

    static func == (
        lhs: TemplateListContentState,
        rhs: TemplateListContentState,
    ) -> Bool {
        lhs.templates == rhs.templates
    }
}
