import Foundation

@MainActor
final class SelectUltrasoundExaminationTypeContentState: SelectUltrasoundExaminationTypeStateProtocol, @MainActor Equatable {
    let recentTypeIds: [String]
    let currentValue: UltrasoundExaminationType?

    init(
        recentTypeIds: [String] = [],
        currentValue: UltrasoundExaminationType? = nil,
    ) {
        self.recentTypeIds = recentTypeIds
        self.currentValue = currentValue
    }

    func copyWith(
        recentTypeIds: [String]? = nil,
        currentValue: UltrasoundExaminationType?? = nil,
    ) -> SelectUltrasoundExaminationTypeContentState {
        SelectUltrasoundExaminationTypeContentState(
            recentTypeIds: recentTypeIds ?? self.recentTypeIds,
            currentValue: currentValue ?? self.currentValue,
        )
    }

    static func == (
        lhs: SelectUltrasoundExaminationTypeContentState,
        rhs: SelectUltrasoundExaminationTypeContentState,
    ) -> Bool {
        lhs.recentTypeIds == rhs.recentTypeIds && lhs.currentValue == rhs.currentValue
    }
}
