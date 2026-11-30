@testable import DoglyadAI
import DoglyadAINetwork
import DoglyadAINeuralModel
import Foundation

@MainActor
final class StateReportRepository: UltrasoundReportRepositoryProtocol {
    var onClear: ((Bool) async throws -> Void)?
    private var isReportsReadFailed = false
    var failedReportsOffset: Int?
    var isSaveFailed = true
    var isGeneratedSaveFailed = false
    var isSelectionSaveFailed = false
    var isSelectionReadFailed = false
    var isRecentTypesReadFailed = false
    var isRecentTypesWriteFailed = false
    var isReportCountReadFailed = false
    var onRecentTypeRecord: (() async throws -> Void)?
    var onSelectionSave: (() async throws -> Void)?
    var audioParseResponse: UltrasoundAudioParseResponse?
    private(set) var audioParseCount = 0
    private(set) var transcriptParseCount = 0
    private(set) var audioModelId: String?
    private(set) var transcriptModelId: String?
    var isServerGenerating = false
    var eventContinuation: AsyncThrowingStream<DServerEvent, Error>.Continuation?
    private(set) var generationCount = 0
    private(set) var saveCount = 0
    private(set) var selectionSaveCount = 0
    private(set) var selectedExaminationTypeId: String?
    private(set) var recentExaminationTypeIds: [String] = []
    private(set) var reports: [UltrasoundExaminationReport] = []

    init() {}

    func prepareGeneration(
        request: UltrasoundReportGenerationRequest,
        photoOptions _: ScanPhotoEncodingOptions,
    ) async throws -> Data {
        let encoder = JSONEncoder()
        encoder.dateEncodingStrategy = .iso8601
        return try encoder.encode(
            request,
        )
    }

    func startGeneration(
        data _: Data,
    ) async throws -> UltrasoundReportGenerationResponse {
        throw URLError(
            .unsupportedURL,
        )
    }

    func generation(
        id: UUID,
    ) async throws -> UltrasoundReportGenerationResponse {
        generationCount += 1
        let report = UltrasoundExaminationModelReport(
            date: Date(),
            modelId: "test",
            description: "Synthetic result",
            conclusion: "Synthetic conclusion",
            recommendations: nil,
        )
        return UltrasoundReportGenerationResponse(
            modelId: "test",
            generationId: id,
            status: isServerGenerating ? .generating : .completed,
            sequence: isServerGenerating ? 1 : 2,
            partialReport: UltrasoundReportPreviewResponse(
                description: nil,
                conclusion: nil,
                recommendations: nil,
                descriptionRemarks: nil,
            ),
            report: isServerGenerating ? nil : report,
            errorCode: nil,
        )
    }

    func generationEvents(
        id _: UUID,
    ) async throws -> AsyncThrowingStream<DServerEvent, Error> {
        AsyncThrowingStream { continuation in
            eventContinuation = continuation
        }
    }

    func cancelGeneration(
        id _: UUID,
    ) async throws -> UltrasoundReportGenerationResponse {
        throw URLError(
            .unsupportedURL,
        )
    }

    func getSelectedExaminationTypeId() async throws -> String? {
        guard !isSelectionReadFailed else {
            throw CocoaError(
                .fileReadUnknown,
            )
        }
        return selectedExaminationTypeId
    }

    func setSelectedExaminationTypeId(
        id: String,
    ) async throws {
        selectionSaveCount += 1
        try await onSelectionSave?()
        guard !isSelectionSaveFailed else {
            throw CocoaError(
                .fileWriteUnknown,
            )
        }
        selectedExaminationTypeId = id
    }

    func getRecentExaminationTypeIds() async throws -> [String] {
        guard !isRecentTypesReadFailed else {
            throw CocoaError(
                .fileReadUnknown,
            )
        }
        return recentExaminationTypeIds
    }

    func setRecentExaminationTypeIds(
        ids: [String],
    ) async throws {
        recentExaminationTypeIds = ids
    }

    func recordRecentExaminationTypeId(
        id: String,
    ) async throws {
        try await onRecentTypeRecord?()
        guard !isRecentTypesWriteFailed else {
            throw CocoaError(
                .fileWriteUnknown,
            )
        }
        recentExaminationTypeIds = UltrasoundExaminationRecentTypes.recording(
            id: id,
            in: recentExaminationTypeIds,
        )
    }

    func getReports(
        limit: Int,
        offset: Int,
    ) async throws -> [UltrasoundExaminationReport] {
        if isReportsReadFailed || failedReportsOffset == offset {
            throw CocoaError(
                .fileReadUnknown,
            )
        }
        return Array(
            reports.dropFirst(
                offset,
            ).prefix(
                limit,
            ),
        )
    }

    func interruptPendingGenerations() async throws {
        reports = reports.map { report in
            guard report.actualModelReport.generation.status == .generating else {
                return report
            }
            var model = report.actualModelReport
            model.generation.status = .interrupted
            return report.replacingModelReport(
                model: model,
            )
        }
    }

    func getReportsCount() async throws -> Int {
        guard !isReportCountReadFailed else {
            throw CocoaError(
                .fileReadUnknown,
            )
        }
        return reports.count
    }

    func setReport(
        report: UltrasoundExaminationReport,
    ) async throws {
        saveCount += 1
        guard !isSaveFailed else {
            throw CocoaError(
                .fileWriteUnknown,
            )
        }
        reports.append(
            report,
        )
    }

    func updateGeneratedReport(
        report: UltrasoundExaminationReport,
    ) async throws {
        guard !isGeneratedSaveFailed else {
            saveCount += 1
            throw CocoaError(
                .fileWriteUnknown,
            )
        }
        try await updateReport(
            report: report,
        )
    }

    func updateReport(
        report: UltrasoundExaminationReport,
    ) async throws {
        saveCount += 1
        guard !isSaveFailed else {
            throw CocoaError(
                .fileWriteUnknown,
            )
        }
        if let index = reports.firstIndex(
            where: {
                $0.id == report.id
            },
        ) {
            reports[
                index,
            ] = report
        }
    }

    func clearAllReports() async throws {
        try await onClear?(
            false,
        )
        reports.removeAll()
    }

    func clearAll() async throws {
        try await onClear?(
            true,
        )
        reports.removeAll()
    }

    func parseAudio(
        audio _: Data,
        selectedNeuralModelId: String,
        examinationTypeId _: String,
    ) async throws -> UltrasoundAudioParseResponse {
        audioParseCount += 1
        audioModelId = selectedNeuralModelId
        if let audioParseResponse {
            return audioParseResponse
        }
        throw URLError(
            .unsupportedURL,
        )
    }

    func parseTranscript(
        selectedNeuralModelId: String,
        examinationTypeId _: String,
        transcript _: String,
    ) async throws -> DNeuralUltrasoundVoiceFormParseResponseDTO {
        transcriptParseCount += 1
        transcriptModelId = selectedNeuralModelId
        if let audioParseResponse {
            return audioParseResponse.result
        }
        throw CocoaError(
            .coderInvalidValue,
        )
    }
}
