import Router

final class SelectNeuralModelArguments: RouteArgumentsProtocol {
    let currentValue: UltrasoundExaminationNeuralModel?
    let onSelected: (UltrasoundExaminationNeuralModel) async throws -> Void

    init(
        currentValue: UltrasoundExaminationNeuralModel? = nil,
        onSelected: @escaping (UltrasoundExaminationNeuralModel) async throws -> Void,
    ) {
        self.currentValue = currentValue
        self.onSelected = onSelected
    }
}
