@testable import DoglyadAI
import DoglyadAIDatabase
import Foundation
import SwiftData
import Testing

@MainActor
struct PatientConsentPersistenceTests {
    init() {}

    @Test(
        arguments: [false, true],
    )
    func consentSurvivesDatabaseAndRequestRoundTrips(
        isPatientConsent: Bool,
    ) throws {
        let container = try ModelContainer(
            for: UltrasoundExaminationDataDB.self,
            configurations: ModelConfiguration(
                isStoredInMemoryOnly: true,
            ),
        )
        let original = ModulePreviewFactory.report.examinationData.toDB()
        original.photos = []
        original.isPatientConsent = isPatientConsent
        let context = ModelContext(
            container,
        )
        context.insert(
            original,
        )
        try context.save()
        let restoredContext = ModelContext(
            container,
        )
        let restored = try #require(
            restoredContext.fetch(
                FetchDescriptor<UltrasoundExaminationDataDB>(),
            ).first,
        )
        let data = UltrasoundExaminationData.fromDB(
            db: restored,
        )
        #expect(
            data.isPatientConsent == isPatientConsent,
        )
        #expect(
            data.toDB().isPatientConsent == isPatientConsent,
        )
        let encoded = try JSONEncoder().encode(
            data,
        )
        let json = try #require(
            JSONSerialization.jsonObject(
                with: encoded,
            ) as? [String: Any],
        )
        #expect(
            json[
                "isPatientConsent",
            ] as? Bool == isPatientConsent,
        )
        #expect(
            try JSONDecoder().decode(
                UltrasoundExaminationData.self,
                from: encoded,
            ) == data,
        )
    }
}
