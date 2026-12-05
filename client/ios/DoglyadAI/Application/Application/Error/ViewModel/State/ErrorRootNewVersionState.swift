import Foundation

@MainActor
final class ErrorRootNewVersionState: ErrorRootStateProtocol, @MainActor Equatable {
    let error: Error
    let update: UpdateConfig

    init(
        error: Error,
    ) {
        self.error = error
        guard case let .newVersion(
            update,
        ) = error as? InitializationError else {
            preconditionFailure(
                "Expected a mandatory version update",
            )
        }
        self.update = update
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
