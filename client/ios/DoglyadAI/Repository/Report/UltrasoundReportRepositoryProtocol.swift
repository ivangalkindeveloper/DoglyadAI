import DoglyadAINetwork
import DoglyadAINeuralModel
import Foundation

protocol UltrasoundReportRepositoryProtocol: AnyObject {
    func prepareGeneration(
        request: UltrasoundReportGenerationRequest,
        photoOptions: ScanPhotoEncodingOptions,
    ) async throws -> Data

    func startGeneration(
        data: Data,
    ) async throws -> UltrasoundReportGenerationResponse

    func generation(
        id: UUID,
    ) async throws -> UltrasoundReportGenerationResponse

    func generationEvents(
        id: UUID,
    ) async throws -> AsyncThrowingStream<DServerEvent, Error>

    func cancelGeneration(
        id: UUID,
    ) async throws -> UltrasoundReportGenerationResponse

    func getSelectedExaminationTypeId() async throws -> String?

    func setSelectedExaminationTypeId(
        id: String,
    ) async throws

    func getRecentExaminationTypeIds() async throws -> [String]

    func setRecentExaminationTypeIds(
        ids: [String],
    ) async throws

    func recordRecentExaminationTypeId(
        id: String,
    ) async throws

    func getReports(
        limit: Int,
        offset: Int,
    ) async throws -> [UltrasoundExaminationReport]

    func interruptPendingGenerations() async throws

    func getReportsCount() async throws -> Int

    func setReport(
        report: UltrasoundExaminationReport,
    ) async throws

    func updateGeneratedReport(
        report: UltrasoundExaminationReport,
    ) async throws

    func updateReport(
        report: UltrasoundExaminationReport,
    ) async throws

    func clearAllReports() async throws

    @MainActor func clearAll() async throws

    func parseAudio(
        audio: Data,
        selectedNeuralModelId: String,
        examinationTypeId: String,
    ) async throws -> UltrasoundAudioParseResponse

    func parseTranscript(
        selectedNeuralModelId: String,
        examinationTypeId: String,
        transcript: String,
    ) async throws -> DNeuralUltrasoundVoiceFormParseResponseDTO
}
