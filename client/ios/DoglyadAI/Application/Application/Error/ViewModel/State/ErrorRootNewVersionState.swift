import Foundation

@MainActor
final class ErrorRootNewVersionState: ErrorRootStateProtocol, @MainActor Equatable {
    let error: Error
    let update: UpdateConfig

    init(
        error: Error,
    ) {
        self.error = error
        switch error as? InitializationError {
        case let .newVersion(
            update,
        ):
            self.update = update
        case .noInternetConnection, .serviceUnavailable, .ultrasoundExaminationTypesEmpty, .ultrasoundExaminationNeuralModelsEmpty, .common, .none:
            preconditionFailure(
                "Expected a mandatory version update",
            )
        }
    }

    static func == (
        lhs: ErrorRootNewVersionState,
        rhs: ErrorRootNewVersionState,
    ) -> Bool {
        lhs === rhs || lhs.error.isEqual(
            to: rhs.error,
        )
            && lhs.update == rhs.update
    }
}
