@testable import DoglyadAIDatabase
import Foundation
import SwiftData
import Testing

@MainActor
struct DatabaseClearTests {
    init() {}

    @Test
    func clearAllRemovesPreferencesTemplatesDraftAndOrphanRecords() async throws {
        let fixture = try LocalResetTestDatabase()
        defer {
            fixture.removeDefaults()
        }
        let database = fixture.database
        for key in DKeyValueKey.allCases {
            fixture.defaults.set(
                "fixture",
                forKey: key.rawValue,
            )
        }

        fixture.defaults.set(
            "preserved",
            forKey: "unrelated-sdk-setting",
        )
        let context = ModelContext(
            database.container,
        )
        context.insert(
            UltrasoundExaminationTemplateDB(
                id: UUID(),
                ultrasoundExaminationTypeId: "type",
                name: "fixture",
                content: "fixture",
            ),
        )
        context.insert(
            UltrasoundExaminationDraftDB(
                examinationNumber: "1",
                patientName: "Fixture",
                patientGenderRawValue: "female",
                patientDateOfBirth: Date(),
                patientHeightCM: "170",
                patientWeightKG: "65",
                patientComplaints: "",
                examinationDescription: "fixture",
                isPatientPreparedForExamination: true,
                photos: [UltrasoundExaminationDraftPhotoDB(
                    id: UUID(),
                    position: 0,
                    data: Data(
                        [1],
                    ),
                    thumbnailData: nil,
                )],
            ),
        )
        context.insert(
            UltrasoundExaminationDraftPhotoDB(
                id: UUID(),
                position: 1,
                data: Data(
                    [2],
                ),
                thumbnailData: nil,
            ),
        )
        context.insert(
            SettingsAIDB(
                selectedNeuralModelId: "fixture",
                temperature: nil,
                maxTokens: nil,
            ),
        )
        try context.save()
        try await database.clearAll()
        try await database.clearAll()
        let fresh = ModelContext(
            database.container,
        )
        #expect(
            try fresh.fetchCount(
                FetchDescriptor<UltrasoundExaminationTemplateDB>(),
            ) == 0,
        )
        #expect(
            try fresh.fetchCount(
                FetchDescriptor<UltrasoundExaminationDraftDB>(),
            ) == 0,
        )
        #expect(
            try fresh.fetchCount(
                FetchDescriptor<UltrasoundExaminationDraftPhotoDB>(),
            ) == 0,
        )
        #expect(
            try fresh.fetchCount(
                FetchDescriptor<SettingsAIDB>(),
            ) == 0,
        )
        for key in DKeyValueKey.allCases {
            #expect(
                fixture.defaults.object(
                    forKey: key.rawValue,
                ) == nil,
            )
        }
        #expect(
            try !database.getOnBoardingCompleted(),
        )
        #expect(
            try database.getIsNeedPatientConsent(),
        )
        #expect(
            try database.getAcceptedLegalDocumentDate() == nil,
        )
        #expect(
            fixture.defaults.string(
                forKey: "unrelated-sdk-setting",
            ) == "preserved",
        )
    }

    @Test
    func failedClinicalClearKeepsAllRecordsAndCanRetry() async throws {
        let suite = UUID().uuidString
        let defaults = try #require(
            UserDefaults(
                suiteName: suite,
            ),
        )
        let directory = FileManager.default.temporaryDirectory.appendingPathComponent(
            suite,
        )
        try FileManager.default.createDirectory(
            at: directory,
            withIntermediateDirectories: true,
        )
        defer {
            defaults.removePersistentDomain(
                forName: suite,
            )
            try? FileManager.default.removeItem(
                at: directory,
            )
        }
        let url = directory.appendingPathComponent(
            "clinical.store",
        )
        let database = try openDatabase(
            at: url,
            defaults: defaults,
        )
        let date = Date()
        try await database.examinationReports.setExaminationReport(
            value: UltrasoundExaminationReportDB(
                date: date,
                settingsAI: SettingsAIDB(
                    selectedNeuralModelId: nil,
                    temperature: nil,
                    maxTokens: nil,
                ),
                examinationData: UltrasoundExaminationDataDB(
                    ultrasoundExaminationTypeId: "test",
                    examinationNumber: "007",
                    patientName: "Fixture",
                    patientGenderRawValue: "male",
                    patientDateOfBirth: date,
                    patientHeight: nil,
                    patientWeight: nil,
                    patientComplaints: nil,
                    examinationDescription: "",
                    isPatientPreparedForExamination: true,
                    isPatientConsent: true,
                ),
                actualModelReport: UltrasoundExaminationModelReportDB(
                    date: date,
                    modelId: "test",
                    description: "Description",
                    conclusion: "Conclusion",
                    recommendations: nil,
                ),
                previousModelReports: [],
            ),
        )
        try await database.examinationTemplates.upsertExaminationTemplate(
            value: UltrasoundExaminationTemplateDB(
                id: UUID(),
                ultrasoundExaminationTypeId: "test",
                name: "Template",
                content: "Body",
            ),
        )
        let generation = database.examinationDraft.generation
        try await database.examinationDraft.upsertDraftForm(
            generation: generation,
            value: UltrasoundExaminationDraftDB(
                examinationNumber: "007",
                patientName: "Fixture",
                patientGenderRawValue: "male",
                patientDateOfBirth: date,
                patientHeightCM: "",
                patientWeightKG: "",
                patientComplaints: "",
                examinationDescription: "",
                isPatientPreparedForExamination: true,
                photos: [UltrasoundExaminationDraftPhotoDB(
                    id: UUID(),
                    position: 0,
                    data: Data(
                        [1],
                    ),
                    thumbnailData: nil,
                )],
            ),
        )
        database.setUserEmail(
            value: "fixture@example.invalid",
        )
        let failure = CocoaError(
            .fileWriteOutOfSpace,
        )
        await #expect(
            throws: failure,
        ) {
            try await database.clearAll(
                draftStore: database.examinationDraft,
                save: { context in
                    #expect(
                        context.hasChanges,
                    )
                    throw failure
                },
            )
        }

        let fresh = try openDatabase(
            at: url,
            defaults: defaults,
        )
        #expect(
            try await fresh.examinationReports.fetchExaminationReportsCount() == 1,
        )
        #expect(
            try await fresh.examinationTemplates.fetchExaminationTemplates {
                $0.map(
                    \.name,
                )
            } == ["Template"],
        )
        #expect(
            try await fresh.examinationDraft.fetchDraft {
                $0?.photos.first?.data
            } == Data(
                [1],
            ),
        )
        #expect(
            try fresh.getUserEmail() == "fixture@example.invalid",
        )
        #expect(
            database.examinationDraft.generation == generation,
        )
        try await database.clearAll()
        #expect(
            try await database.examinationReports.fetchExaminationReportsCount() == 0,
        )
        #expect(
            try await database.examinationTemplates.fetchExaminationTemplates {
                $0.isEmpty
            },
        )
        #expect(
            try await database.examinationDraft.fetchDraft {
                $0 == nil
            },
        )
        #expect(
            try database.getUserEmail() == nil,
        )
        #expect(
            database.examinationDraft.generation != generation,
        )
    }

    @Test
    func reopeningCompletesInterruptedPreferenceResetOnlyOnce() async throws {
        let suite = UUID().uuidString
        let defaults = try #require(
            UserDefaults(
                suiteName: suite,
            ),
        )
        let directory = FileManager.default.temporaryDirectory.appendingPathComponent(
            suite,
        )
        try FileManager.default.createDirectory(
            at: directory,
            withIntermediateDirectories: true,
        )
        defer {
            defaults.removePersistentDomain(
                forName: suite,
            )
            try? FileManager.default.removeItem(
                at: directory,
            )
        }
        let url = directory.appendingPathComponent(
            "clinical.store",
        )
        do {
            let legacySchema = Schema(
                DDatabase.clinicalModels,
            )
            let legacyContainer = try ModelContainer(
                for: legacySchema,
                configurations: ModelConfiguration(
                    schema: legacySchema,
                    url: url,
                    cloudKitDatabase: .none,
                ),
            )
            let context = ModelContext(
                legacyContainer,
            )
            context.insert(
                UltrasoundExaminationTemplateDB(
                    id: UUID(),
                    ultrasoundExaminationTypeId: "test",
                    name: "Existing",
                    content: "Body",
                ),
            )
            try context.save()
            defaults.set(
                "old@example.invalid",
                forKey: DKeyValueKey.userEmail.rawValue,
            )
        }
        do {
            let database = try openDatabase(
                at: url,
                defaults: defaults,
            )
            #expect(
                try database.getUserEmail() == "old@example.invalid",
            )
            #expect(
                try await database.examinationTemplates.fetchExaminationTemplates {
                    $0.map(
                        \.name,
                    )
                } == ["Existing"],
            )
            defaults.set(
                "keep",
                forKey: "unrelated-sdk-setting",
            )
            let previous = try #require(
                defaults.persistentDomain(
                    forName: suite,
                ),
            )
            try await database.clearAll()
            defaults.setPersistentDomain(
                previous,
                forName: suite,
            )
        }
        let recovered = try openDatabase(
            at: url,
            defaults: defaults,
        )
        #expect(
            try await recovered.examinationTemplates.fetchExaminationTemplates {
                $0.isEmpty
            },
        )
        #expect(
            try recovered.getUserEmail() == nil,
        )
        #expect(
            defaults.string(
                forKey: "unrelated-sdk-setting",
            ) == "keep",
        )
        recovered.setUserEmail(
            value: "new@example.invalid",
        )
        #expect(
            try openDatabase(
                at: url,
                defaults: defaults,
            ).getUserEmail() == "new@example.invalid",
        )
    }

    private func openDatabase(
        at url: URL,
        defaults: UserDefaults,
    ) throws -> DDatabase {
        let schema = Schema(
            DDatabase.clinicalModels + [ClinicalDataResetDB.self],
        )
        return try DDatabase(
            defaults: defaults,
            container: ModelContainer(
                for: schema,
                configurations: ModelConfiguration(
                    schema: schema,
                    url: url,
                    cloudKitDatabase: .none,
                ),
            ),
        )
    }
}
