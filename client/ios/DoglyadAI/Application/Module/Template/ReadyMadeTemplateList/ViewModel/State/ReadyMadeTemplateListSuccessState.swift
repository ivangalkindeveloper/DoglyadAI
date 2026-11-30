@MainActor
final class ReadyMadeTemplateListSuccessState: ReadyMadeTemplateListStateProtocol, @MainActor Equatable {
    let templates: [UltrasoundExaminationReadyMadeTemplate]

    init(
        templates: [UltrasoundExaminationReadyMadeTemplate],
    ) {
        self.templates = templates
    }

    static func == (
        lhs: ReadyMadeTemplateListSuccessState,
        rhs: ReadyMadeTemplateListSuccessState,
    ) -> Bool {
        lhs.templates == rhs.templates
    }
}
