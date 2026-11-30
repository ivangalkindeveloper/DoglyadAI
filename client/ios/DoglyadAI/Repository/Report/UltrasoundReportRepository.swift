import DoglyadAIDatabase
import DoglyadAINetwork
import DoglyadAINeuralModel
import Foundation

final class UltrasoundReportRepository: UltrasoundReportRepositoryProtocol {
    private let database: DDatabaseProtocol
    private let httpClient: DHttpClientProtocol

    init(
        database: DDatabaseProtocol,
        httpClient: DHttpClientProtocol,
    ) {
        self.database = database
        self.httpClient = httpClient
    }

    func prepareGeneration(
        request: UltrasoundReportGenerationRequest,
        photoOptions: ScanPhotoEncodingOptions,
    ) async throws -> Data {
        let encoder = JSONEncoder()
        encoder.dateEncodingStrategy = .iso8601
        encoder.userInfo[
            .scanPhotoEncodingOptions,
        ] = photoOptions
        return try encoder.encode(
            request,
        )
    }

    func startGeneration(
        data: Data,
    ) async throws -> UltrasoundReportGenerationResponse {
        try await httpClient.post(
            endPoint: "/ultrasound/report_generations",
            data: data,
        )
    }

    func generation(
        id: UUID,
    ) async throws -> UltrasoundReportGenerationResponse {
        try await httpClient.get(
            endPoint: "/ultrasound/report_generations/\(id.uuidString)",
        )
    }

    func generationEvents(
        id: UUID,
    ) async throws -> AsyncThrowingStream<DServerEvent, Error> {
        try await httpClient.serverEvents(
            endPoint: "/ultrasound/report_generations/\(id.uuidString)/events",
        )
    }

    func cancelGeneration(
        id: UUID,
    ) async throws -> UltrasoundReportGenerationResponse {
        try await httpClient.post(
            endPoint: "/ultrasound/report_generations/\(id.uuidString)/cancel",
        )
    }

    func getSelectedExaminationTypeId() async throws -> String? {
        try database.getSelectedUltrasoundExaminationTypeId()
    }

    func setSelectedExaminationTypeId(
        id: String,
    ) async throws {
        database.setSelectedUltrasoundExaminationTypeId(
            value: id,
        )
    }

    func getRecentExaminationTypeIds() async throws -> [String] {
        try database.getRecentUltrasoundExaminationTypeIds()
    }

    func setRecentExaminationTypeIds(
        ids: [String],
    ) async throws {
        database.setRecentUltrasoundExaminationTypeIds(
            values: Array(
                ids.prefix(
                    UltrasoundExaminationRecentTypes.maximumCount,
                ),
            ),
        )
    }

    func recordRecentExaminationTypeId(
        id: String,
    ) async throws {
        try await setRecentExaminationTypeIds(
            ids: UltrasoundExaminationRecentTypes.recording(
                id: id,
                in: getRecentExaminationTypeIds(),
            ),
        )
    }

    func getReports(
        limit: Int,
        offset: Int,
    ) async throws -> [UltrasoundExaminationReport] {
        try await database.examinationReports.fetchExaminationReports(
            limit: limit,
            offset: offset,
        ) { models in
            models.map {
                UltrasoundExaminationReport.fromDB(
                    db: $0,
                )
            }
        }
    }

    func interruptPendingGenerations() async throws {
        try await database.examinationReports.updateGenerations(
            fromStatus: UltrasoundReportGenerationStatus.generating.rawValue,
            toStatus: UltrasoundReportGenerationStatus.interrupted.rawValue,
        )
    }

    func getReportsCount() async throws -> Int {
        try await database.examinationReports.fetchExaminationReportsCount()
    }

    func setReport(
        report: UltrasoundExaminationReport,
    ) async throws {
        try await database.examinationReports.setExaminationReport(
            value: report.toDB(),
        )
    }

    func updateGeneratedReport(
        report: UltrasoundExaminationReport,
    ) async throws {
        guard let generationId = report.actualModelReport.generation.id else {
            return
        }
        try await database.examinationReports.updateGeneratedReport(
            reportId: report.id,
            generationId: generationId,
            value: report.actualModelReport.toDB(),
        )
    }

    func updateReport(
        report: UltrasoundExaminationReport,
    ) async throws {
        try await database.examinationReports.updateExaminationReport(
            value: report.toDB(),
        )
    }

    func clearAllReports() async throws {
        try await database.examinationReports.clearAllExaminationReports()
    }

    @MainActor func clearAll() async throws {
        try await database.clearAll()
    }

    func parseAudio(
        audio: Data,
        selectedNeuralModelId: String,
        examinationTypeId: String,
    ) async throws -> UltrasoundAudioParseResponse {
        try await httpClient.post(
            endPoint: "/ultrasound/parse_audio",
            queryParameters: [
                "selectedNeuralModelId": selectedNeuralModelId,
                "ultrasoundExaminationTypeId": examinationTypeId,
            ],
            data: audio,
            headers: [
                "Content-Type": "application/octet-stream",
            ],
        )
    }

    func parseTranscript(
        selectedNeuralModelId: String,
        examinationTypeId: String,
        transcript: String,
    ) async throws -> DNeuralUltrasoundVoiceFormParseResponseDTO {
        let request = UltrasoundVoiceFormParseRequest(
            selectedNeuralModelId: selectedNeuralModelId,
            ultrasoundExaminationTypeId: examinationTypeId,
            transcript: transcript,
        )
        return try await httpClient.post(
            endPoint: "/ultrasound/parse_transcript",
            body: request,
        )
    }
}
