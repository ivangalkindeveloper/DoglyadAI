import Foundation

struct UltrasoundReportGeneration: Equatable, Sendable {
    var status: UltrasoundReportGenerationStatus = .completed
    var id: UUID?
    var requestData: Data?
    var sequence: Int = -1

    init(
        status: UltrasoundReportGenerationStatus = .completed,
        id: UUID? = nil,
        requestData: Data? = nil,
        sequence: Int = -1,
    ) {
        self.status = status
        self.id = id
        self.requestData = requestData
        self.sequence = sequence
    }
}
