import Foundation

@MainActor
final class HistoryErrorState: HistoryStateProtocol, @MainActor Equatable {
    private let error: Error

    init(
        error: Error,
    ) {
        self.error = error
    }

    static func == (
        lhs: HistoryErrorState,
        rhs: HistoryErrorState,
    ) -> Bool {
        lhs === rhs || lhs.error.isEqual(
            to: rhs.error,
        )
    }
}
