@testable import DoglyadAI
import DoglyadAIDatabase
@testable import DoglyadAINetwork
import Foundation
import SwiftData
import Testing

struct ReportStreamingTests {
    init() {}

    @Test
    func eventDecoderKeepsUTF8AcrossChunksAndRejectsTruncation() throws {
        let wire = Data(
            "id: 12\r\nevent: reportDelta\r\ndata: Привет\r\ndata: 世界\r\n\r\n".utf8,
        )
        var decoder = DServerEventDecoder()
        var events: [DServerEvent] = []
        for byte in wire {
            events += try decoder.append(
                data: Data(
                    [byte],
                ),
            )
        }
        try decoder.finish()
        #expect(
            events.count == 1,
        )
        #expect(
            events.first?.id == "12",
        )
        #expect(
            events.first?.event == "reportDelta",
        )
        #expect(
            events.first?.data == Data(
                "Привет\n世界".utf8,
            ),
        )
        _ = try decoder.append(
            data: Data(
                "data: unfinished".utf8,
            ),
        )
        #expect(
            throws: URLError.self,
        ) {
            try decoder.finish()
        }
    }

    @Test
    func finalServerSnapshotDecodesDateAndDoesNotTreatPreviewAsFinal() throws {
        let json = #"{"modelId":"test","generationId":"11111111-1111-1111-1111-111111111111","status":"completed","sequence":7,"partialReport":{"description":"Preview"},"report":{"date":"2026-11-01T10:00:00.123456Z","modelId":"test","description":"Validated","conclusion":"Conclusion","photoRemarks":[]},"errorCode":null}"#
        let decoder = JSONDecoder()
        decoder.dateDecodingStrategy = .iso8601
        let result = try decoder.decode(
            UltrasoundReportGenerationResponse.self,
            from: Data(
                json.utf8,
            ),
        )
        #expect(
            result.report?.description == "Validated",
        )
        #expect(
            result.partialReport.description == "Preview",
        )
        #expect(
            result.report?.generation.status == .completed,
        )
    }

    @MainActor @Test
    func persistenceKeepsAttemptIdentityAndOldReportsDefaultToCompleted() throws {
        let container = try ModelContainer(
            for: UltrasoundExaminationModelReportDB.self,
            configurations: ModelConfiguration(
                isStoredInMemoryOnly: true,
            ),
        )
        let context = ModelContext(
            container,
        )
        let id = UUID()
        let model = UltrasoundExaminationModelReport(
            date: Date(),
            modelId: "test",
            description: "Partial",
            conclusion: "",
            recommendations: nil,
            generation: UltrasoundReportGeneration(
                status: .interrupted,
                id: id,
                requestData: Data(
                    "snapshot".utf8,
                ),
                sequence: 4,
            ),
        )
        context.insert(
            model.toDB(),
        )
        let old = UltrasoundExaminationModelReportDB(
            date: Date(),
            modelId: "old",
            description: "Original",
            conclusion: "Original conclusion",
            recommendations: nil,
        )
        context.insert(
            old,
        )
        try context.save()
        let rows = try context.fetch(
            FetchDescriptor<UltrasoundExaminationModelReportDB>(),
        )
        let row = try #require(
            rows.first(
                where: {
                    $0.generation?.id == id
                },
            ),
        )
        let restored = UltrasoundExaminationModelReport.fromDB(
            db: row,
        )
        #expect(
            restored.generation.status == .interrupted,
        )
        #expect(
            restored.generation.requestData == Data(
                "snapshot".utf8,
            ),
        )
        #expect(
            restored.generation.sequence == 4,
        )
        #expect(
            UltrasoundExaminationModelReport.fromDB(
                db: old,
            ).generation.status == .completed,
        )
    }

    @MainActor @Test
    func startupInterruptionAndPartialWritesKeepOneHistoryEntry() async throws {
        let container = try ModelContainer(
            for: UltrasoundExaminationReportDB.self,
            configurations: ModelConfiguration(
                isStoredInMemoryOnly: true,
            ),
        )
        let store = DExaminationReportsStore(
            modelContainer: container,
        )
        let generationId = UUID()
        let model = UltrasoundExaminationModelReport(
            date: Date(),
            modelId: "test",
            description: "Partial",
            conclusion: "",
            recommendations: nil,
            generation: UltrasoundReportGeneration(
                status: .generating,
                id: generationId,
                requestData: Data(
                    "request".utf8,
                ),
                sequence: 1,
            ),
        )
        let report = UltrasoundExaminationReport(
            date: Date(),
            settingsAI: SettingsAI(
                selectedNeuralModelId: "test",
                isMarkdown: false,
                temperature: nil,
                maxTokens: nil,
            ),
            examinationData: UltrasoundExaminationData(
                ultrasoundExaminationTypeId: "bladder",
                photos: [],
                examinationNumber: "1",
                patientName: "Synthetic",
                patientGender: .female,
                patientDateOfBirth: Date(),
                patientHeight: nil,
                patientWeight: nil,
                patientComplaints: nil,
                examinationDescription: "Synthetic",
                isPatientPreparedForExamination: true,
                isPatientConsent: true,
            ),
            actualModelReport: model,
            previousModelReports: [],
        )
        try await store.setExaminationReport(
            value: report.toDB(),
        )
        try await store.updateGenerations(
            fromStatus: UltrasoundReportGenerationStatus.generating.rawValue,
            toStatus: UltrasoundReportGenerationStatus.interrupted.rawValue,
        )
        let interrupted = try await store.fetchExaminationReports(
            limit: 10,
            offset: 0,
        ) {
            $0.map {
                UltrasoundExaminationReport.fromDB(
                    db: $0,
                )
            }
        }
        #expect(
            interrupted.first?.actualModelReport.generation.status == .interrupted,
        )
        #expect(
            interrupted.first?.actualModelReport.description == "Partial",
        )
        var complete = model
        complete.generation.status = .completed
        complete.generation.sequence = 2
        try await store.updateGeneratedReport(
            reportId: report.id,
            generationId: generationId,
            value: complete.toDB(),
        )

        try await store.updateGeneratedReport(
            reportId: report.id,
            generationId: UUID(),
            value: model.toDB(),
        )
        let stored = try await store.fetchExaminationReports(
            limit: 10,
            offset: 0,
        ) {
            $0.map {
                UltrasoundExaminationReport.fromDB(
                    db: $0,
                )
            }
        }
        let saved = try #require(
            stored.first,
        )
        #expect(
            saved.actualModelReport.generation.status == .completed,
        )
        #expect(
            saved.actualModelReport.generation.sequence == 2,
        )
        try await store.updateGenerations(
            fromStatus: UltrasoundReportGenerationStatus.generating.rawValue,
            toStatus: UltrasoundReportGenerationStatus.interrupted.rawValue,
        )
        let afterRestart = try await store.fetchExaminationReports(
            limit: 10,
            offset: 0,
        ) {
            $0.map {
                UltrasoundExaminationReport.fromDB(
                    db: $0,
                )
            }
        }
        #expect(
            afterRestart.first?.actualModelReport.generation.status == .completed,
        )
        let count = try await store.fetchExaminationReportsCount()
        #expect(
            count == 1,
        )
    }
}
