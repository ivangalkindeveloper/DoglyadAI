import Foundation

struct UltrasoundReportGenerationRequest: Codable {
    private let requestId: UUID
    let examination: UltrasoundExaminationRequest
    private let replacesGenerationId: UUID?

    init(
        requestId: UUID,
        examination: UltrasoundExaminationRequest,
        replacesGenerationId: UUID?,
    ) {
        self.requestId = requestId
        self.examination = examination
        self.replacesGenerationId = replacesGenerationId
    }
}
