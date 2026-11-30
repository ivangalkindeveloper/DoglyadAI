import Router

final class ReadyMadeTemplateListArguments: RouteArgumentsProtocol {
    let onTemplateSelected: (UltrasoundExaminationReadyMadeTemplate) -> Void

    init(
        onTemplateSelected: @escaping (UltrasoundExaminationReadyMadeTemplate) -> Void,
    ) {
        self.onTemplateSelected = onTemplateSelected
    }
}
