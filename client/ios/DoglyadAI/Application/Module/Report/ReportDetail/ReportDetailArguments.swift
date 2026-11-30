import Router

final class ReportDetailArguments: RouteArgumentsProtocol {
    let report: UltrasoundExaminationReport

    init(
        report: UltrasoundExaminationReport,
    ) {
        self.report = report
    }
}
