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
}
