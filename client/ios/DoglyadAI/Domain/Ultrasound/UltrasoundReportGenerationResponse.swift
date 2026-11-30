import Foundation

struct UltrasoundReportGenerationResponse: Decodable, Sendable {
    let modelId: String
    let generationId: UUID
    let status: UltrasoundReportGenerationServerStatus
    let sequence: Int
    let partialReport: UltrasoundReportPreviewResponse
    let report: UltrasoundExaminationModelReport?
    private let errorCode: String?

    init(
        modelId: String,
        generationId: UUID,
        status: UltrasoundReportGenerationServerStatus,
        sequence: Int,
        partialReport: UltrasoundReportPreviewResponse,
        report: UltrasoundExaminationModelReport?,
        errorCode: String?,
    ) {
        self.modelId = modelId
        self.generationId = generationId
        self.status = status
        self.sequence = sequence
        self.partialReport = partialReport
        self.report = report
        self.errorCode = errorCode
    }
}
