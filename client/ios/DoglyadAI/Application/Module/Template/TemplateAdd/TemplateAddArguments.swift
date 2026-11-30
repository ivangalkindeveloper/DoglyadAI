import Router

final class TemplateAddArguments: RouteArgumentsProtocol {
    let onTemplatesChanged: (() -> Void)?
    let onAddSuccess: ((UltrasoundExaminationTemplate) async throws -> Void)?

    init(
        onTemplatesChanged: (() -> Void)? = nil,
        onAddSuccess: ((UltrasoundExaminationTemplate) async throws -> Void)? = nil,
    ) {
        self.onTemplatesChanged = onTemplatesChanged
        self.onAddSuccess = onAddSuccess
    }
}
