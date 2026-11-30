@testable import DoglyadAIDatabase
import Foundation
import Testing

@MainActor
struct DatabasePreferenceTests {
    init() {}

    @Test
    func absentPreferencesUseDefaultsAndStoredValuesRoundTrip() throws {
        let fixture = try LocalResetTestDatabase()
        defer {
            fixture.removeDefaults()
        }
        let database = fixture.database
        for key in DKeyValueKey.allCases {
            fixture.defaults.removeObject(
                forKey: key.rawValue,
            )
        }
        #expect(
            try !database.getOnBoardingCompleted(),
        )
        #expect(
            try database.getIsNeedPatientConsent(),
        )
        #expect(
            try database.getIsRecommendationsIncluded(),
        )
        #expect(
            try database.getIsPhotoRemarks(),
        )
        #expect(
            try database.getIsDescriptionRemarks(),
        )
        #expect(
            try database.getIsRemarksVisible(),
        )
        #expect(
            try database.getUserEmail() == nil,
        )
        #expect(
            try database.getRecentUltrasoundExaminationTypeIds().isEmpty,
        )
        database.setIsNeedPatientConsent(
            isNeedPatientConsent: false,
        )
        database.setOnBoardingCompleted(
            isCompleted: true,
        )
        database.setUserEmail(
            value: "test@example.invalid",
        )
        database.setRecentUltrasoundExaminationTypeIds(
            values: ["thyroid"],
        )
        let date = Date(
            timeIntervalSince1970: 123456,
        )
        database.setAcceptedLegal(
            documentDate: date,
            acceptedAt: date,
        )
        #expect(
            try !database.getIsNeedPatientConsent(),
        )
        #expect(
            try database.getOnBoardingCompleted(),
        )
        #expect(
            try database.getUserEmail() == "test@example.invalid",
        )
        #expect(
            try database.getRecentUltrasoundExaminationTypeIds() == ["thyroid"],
        )
        #expect(
            try database.getAcceptedLegalDocumentDate() == date,
        )
        #expect(
            try database.getLegalAcceptedAt() == date,
        )
    }

    @Test
    func malformedStoredValuesPropagateInsteadOfBecomingDefaults() throws {
        let fixture = try LocalResetTestDatabase()
        defer {
            fixture.removeDefaults()
        }
        let database = fixture.database
        let flags: [(DKeyValueKey, () throws -> Bool)] = [
            (.isOnBoardingCompleted, database.getOnBoardingCompleted),
            (.isNeedPatientConsent, database.getIsNeedPatientConsent),
            (.isRecommendationsIncluded, database.getIsRecommendationsIncluded),
            (.isPhotoRemarks, database.getIsPhotoRemarks),
            (.isDescriptionRemarks, database.getIsDescriptionRemarks),
            (.isRemarksVisible, database.getIsRemarksVisible),
        ]
        for (key, read) in flags {
            fixture.defaults.set(
                "false",
                forKey: key.rawValue,
            )
            #expect(
                throws: CocoaError.self,
            ) {
                try read()
            }
            fixture.defaults.set(
                1,
                forKey: key.rawValue,
            )
            #expect(
                throws: CocoaError.self,
            ) {
                try read()
            }
        }
        fixture.defaults.set(
            42,
            forKey: DKeyValueKey.userEmail.rawValue,
        )
        #expect(
            throws: CocoaError.self,
        ) {
            try database.getUserEmail()
        }
        fixture.defaults.set(
            [42],
            forKey: DKeyValueKey.recentUltrasoundExaminationTypeIds.rawValue,
        )
        #expect(
            throws: CocoaError.self,
        ) {
            try database.getRecentUltrasoundExaminationTypeIds()
        }
        fixture.defaults.set(
            "broken",
            forKey: DKeyValueKey.acceptedLegalDocumentDate.rawValue,
        )
        #expect(
            throws: CocoaError.self,
        ) {
            try database.getAcceptedLegalDocumentDate()
        }
    }
}
