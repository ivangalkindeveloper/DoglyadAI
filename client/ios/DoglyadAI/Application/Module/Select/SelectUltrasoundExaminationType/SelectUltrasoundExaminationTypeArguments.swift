import Router

final class SelectUltrasoundExaminationTypeArguments: RouteArgumentsProtocol {
    let currentValue: UltrasoundExaminationType?
    let onSelected: (UltrasoundExaminationType) async throws -> Void

    init(
        currentValue: UltrasoundExaminationType? = nil,
        onSelected: @escaping (UltrasoundExaminationType) async throws -> Void,
    ) {
        self.currentValue = currentValue
        self.onSelected = onSelected
    }
}
