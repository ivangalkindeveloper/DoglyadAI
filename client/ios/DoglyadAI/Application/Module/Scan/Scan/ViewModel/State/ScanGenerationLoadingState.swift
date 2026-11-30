import Foundation

@MainActor
final class ScanGenerationLoadingState: ScanStateProtocol, @MainActor Equatable {
    private let snapshot: UltrasoundExaminationDraftForm

    init(
        snapshot: UltrasoundExaminationDraftForm,
    ) {
        self.snapshot = snapshot
    }

    static func == (
        lhs: ScanGenerationLoadingState,
        rhs: ScanGenerationLoadingState,
    ) -> Bool {
        lhs.snapshot == rhs.snapshot
    }
}
