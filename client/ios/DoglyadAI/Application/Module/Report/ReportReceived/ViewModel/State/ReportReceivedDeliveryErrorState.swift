import Foundation

@MainActor
final class ReportReceivedDeliveryErrorState: ReportReceivedStateProtocol, @MainActor Equatable {
    let report: UltrasoundExaminationReport
    private let error: Error

    init(
        report: UltrasoundExaminationReport,
        error: Error,
    ) {
        self.report = report
        self.error = error
    }

    static func == (
        lhs: ReportReceivedDeliveryErrorState,
        rhs: ReportReceivedDeliveryErrorState,
    ) -> Bool {
        lhs === rhs || lhs.report == rhs.report && lhs.error.isEqual(
            to: rhs.error,
        )
    }
}
