import Foundation

@MainActor
protocol SelectNeuralModelStateProtocol: AnyObject {
    var currentValue: UltrasoundExaminationNeuralModel? {
        get
    }

    func copyWith(
        currentValue: UltrasoundExaminationNeuralModel??,
    ) -> SelectNeuralModelInitialState
}
