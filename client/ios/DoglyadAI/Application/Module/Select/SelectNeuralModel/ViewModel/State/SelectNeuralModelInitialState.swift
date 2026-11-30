import Foundation

@MainActor
final class SelectNeuralModelInitialState: SelectNeuralModelStateProtocol, @MainActor Equatable {
    let currentValue: UltrasoundExaminationNeuralModel?

    init(
        currentValue: UltrasoundExaminationNeuralModel? = nil,
    ) {
        self.currentValue = currentValue
    }

    func copyWith(
        currentValue: UltrasoundExaminationNeuralModel?? = nil,
    ) -> SelectNeuralModelInitialState {
        SelectNeuralModelInitialState(
            currentValue: currentValue ?? self.currentValue,
        )
    }

    static func == (
        lhs: SelectNeuralModelInitialState,
        rhs: SelectNeuralModelInitialState,
    ) -> Bool {
        lhs.currentValue == rhs.currentValue
    }
}
