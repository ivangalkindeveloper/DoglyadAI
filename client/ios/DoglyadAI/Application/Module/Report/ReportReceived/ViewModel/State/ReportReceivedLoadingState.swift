@MainActor
final class ReportReceivedLoadingState: ReportReceivedStateProtocol, @MainActor Equatable {
    let report: UltrasoundExaminationReport

    init(
        report: UltrasoundExaminationReport,
    ) {
        self.report = report
    }

    func copyWith(
        report: UltrasoundExaminationReport? = nil,
    ) -> ReportReceivedLoadingState {
        ReportReceivedLoadingState(
            report: report ?? self.report,
        )
    }

    static func == (
        lhs: ReportReceivedLoadingState,
        rhs: ReportReceivedLoadingState,
    ) -> Bool {
        lhs.report == rhs.report
    }
}
