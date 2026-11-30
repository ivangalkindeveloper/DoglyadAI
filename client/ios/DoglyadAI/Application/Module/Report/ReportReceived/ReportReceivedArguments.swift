import Router

final class ReportReceivedArguments: RouteArgumentsProtocol {
    let isReportNavigationAvailable: Bool
    let report: UltrasoundExaminationReport

    init(
        isReportNavigationAvailable: Bool = true,
        report: UltrasoundExaminationReport,
    ) {
        self.isReportNavigationAvailable = isReportNavigationAvailable
        self.report = report
    }
}
