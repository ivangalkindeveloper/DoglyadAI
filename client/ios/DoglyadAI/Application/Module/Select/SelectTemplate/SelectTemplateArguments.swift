import Router

final class SelectTemplateArguments: RouteArgumentsProtocol {
    let templates: [UltrasoundExaminationTemplate]
    let currentValue: UltrasoundExaminationTemplate?
    let onSelected: (UltrasoundExaminationTemplate) async throws -> Void

    init(
        templates: [UltrasoundExaminationTemplate],
        currentValue: UltrasoundExaminationTemplate? = nil,
        onSelected: @escaping (UltrasoundExaminationTemplate) async throws -> Void,
    ) {
        self.templates = templates
        self.currentValue = currentValue
        self.onSelected = onSelected
    }
}
