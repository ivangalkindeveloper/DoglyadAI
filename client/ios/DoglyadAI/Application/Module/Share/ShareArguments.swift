import Router

final class ShareArguments: RouteArgumentsProtocol {
    let report: UltrasoundExaminationReport

    init(
        report: UltrasoundExaminationReport,
    ) {
        self.report = report
    }
}
