@MainActor
final class ReportReceivedContentState: ReportReceivedStateProtocol, @MainActor Equatable {
    let report: UltrasoundExaminationReport

    init(
        report: UltrasoundExaminationReport,
    ) {
        self.report = report
    }

    func copyWith(
        report: UltrasoundExaminationReport? = nil,
    ) -> ReportReceivedContentState {
        ReportReceivedContentState(
            report: report ?? self.report,
        )
    }

    static func == (
        lhs: ReportReceivedContentState,
        rhs: ReportReceivedContentState,
    ) -> Bool {
        lhs.report == rhs.report
    }
}
