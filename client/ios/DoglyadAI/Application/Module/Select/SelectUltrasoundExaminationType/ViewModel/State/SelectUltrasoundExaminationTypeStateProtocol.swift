import Foundation

@MainActor
protocol SelectUltrasoundExaminationTypeStateProtocol: AnyObject {
    var recentTypeIds: [String] {
        get
    }
    var currentValue: UltrasoundExaminationType? {
        get
    }

    func copyWith(
        recentTypeIds: [String]?,
        currentValue: UltrasoundExaminationType??,
    ) -> SelectUltrasoundExaminationTypeContentState
}
