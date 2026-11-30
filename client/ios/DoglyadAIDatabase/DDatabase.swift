import CoreFoundation
import Foundation
import SwiftData

public final class DDatabase: DDatabaseProtocol {
    private let defaults: UserDefaults
    private(set) var container: ModelContainer
    public let examinationReports: DExaminationReportsStore
    public let examinationTemplates: DExaminationTemplatesStore
    public let examinationDraft: DExaminationDraftStore

    public init(
        defaults: UserDefaults = .standard,
        isStoredInMemoryOnly: Bool = false,
    ) throws {
        let schema = Schema(
            [
                SettingsAIDB.self,
                UltrasoundExaminationReportDB.self,
                UltrasoundExaminationDataDB.self,
                UltrasoundExaminationScanPhotoDB.self,
                UltrasoundExaminationModelReportDB.self,
                UltrasoundReportGenerationDB.self,
                UltrasoundExaminationPhotoRemarksDB.self,
                UltrasoundExaminationPhotoRemarkPointDB.self,
                UltrasoundExaminationTemplateDB.self,
                UltrasoundExaminationDraftDB.self,
                UltrasoundExaminationDraftPhotoDB.self,
            ],
        )
        self.defaults = defaults
        container = try ModelContainer(
            for: schema,
            configurations: ModelConfiguration(
                schema: schema,
                isStoredInMemoryOnly: isStoredInMemoryOnly,
            ),
        )
        examinationReports = DExaminationReportsStore(
            modelContainer: container,
        )
        examinationTemplates = DExaminationTemplatesStore(
            modelContainer: container,
        )
        examinationDraft = DExaminationDraftStore(
            modelContainer: container,
        )
    }

    public func clearAll() async throws {
        try await examinationReports.clearAllExaminationReports()
        try await examinationTemplates.clearAllExaminationTemplates()
        try await examinationDraft.clearDraft()
        for key in DKeyValueKey.allCases {
            removeValue(
                key: key,
            )
        }
    }

    public func getAcceptedLegalDocumentDate() throws -> Date? {
        try date(
            for: .acceptedLegalDocumentDate,
        )
    }

    public func getLegalAcceptedAt() throws -> Date? {
        try date(
            for: .legalAcceptedAt,
        )
    }

    public func setAcceptedLegal(
        documentDate: Date,
        acceptedAt: Date,
    ) {
        setValue(
            value: documentDate.timeIntervalSince1970,
            key: .acceptedLegalDocumentDate,
        )
        setValue(
            value: acceptedAt.timeIntervalSince1970,
            key: .legalAcceptedAt,
        )
    }

    public func getSettingsAIData() throws -> Data? {
        guard let value = defaults.object(
            forKey: DKeyValueKey.settingsAI.rawValue,
        ) else {
            return nil
        }
        guard let data = value as? Data else {
            throw CocoaError(
                .coderReadCorrupt,
            )
        }
        return data
    }

    public func setSettingsAIData(
        value: Data,
    ) {
        setValue(
            value: value,
            key: .settingsAI,
        )
    }

    public func getOnBoardingCompleted() throws -> Bool {
        try getBool(
            key: .isOnBoardingCompleted,
        )
    }

    public func setOnBoardingCompleted(
        isCompleted: Bool,
    ) {
        setValue(
            value: isCompleted,
            key: .isOnBoardingCompleted,
        )
    }

    public func getSelectedUltrasoundExaminationTemplateId() throws -> UUID? {
        guard let value = try getString(
            key: .selectedUltrasoundExaminationTemplateId,
        ) else {
            return nil
        }
        return UUID(
            uuidString: value,
        )
    }

    public func setSelectedUltrasoundExaminationTemplateId(
        value: UUID,
    ) {
        setValue(
            value: value.uuidString,
            key: .selectedUltrasoundExaminationTemplateId,
        )
    }

    public func removeSelectedUltrasoundExaminationTemplateId() {
        removeValue(
            key: .selectedUltrasoundExaminationTemplateId,
        )
    }

    public func getSelectedUltrasoundExaminationTypeId() throws -> String? {
        try getString(
            key: .selectedUltrasoundExaminationTypeId,
        )
    }

    public func setSelectedUltrasoundExaminationTypeId(
        value: String,
    ) {
        setValue(
            value: value,
            key: .selectedUltrasoundExaminationTypeId,
        )
    }

    public func getRecentUltrasoundExaminationTypeIds() throws -> [String] {
        guard let value = defaults.object(
            forKey: DKeyValueKey.recentUltrasoundExaminationTypeIds.rawValue,
        ) else {
            return []
        }
        guard let values = value as? [String] else {
            throw CocoaError(
                .coderReadCorrupt,
            )
        }
        return values
    }

    public func setRecentUltrasoundExaminationTypeIds(
        values: [String],
    ) {
        setValue(
            value: values,
            key: .recentUltrasoundExaminationTypeIds,
        )
    }

    public func getIsPhotoRemarks() throws -> Bool {
        try getUserSettingsFlag(
            key: .isPhotoRemarks,
        )
    }

    public func setIsPhotoRemarks(
        isEnabled: Bool,
    ) {
        setValue(
            value: isEnabled,
            key: .isPhotoRemarks,
        )
    }

    public func getIsDescriptionRemarks() throws -> Bool {
        try getUserSettingsFlag(
            key: .isDescriptionRemarks,
        )
    }

    public func setIsDescriptionRemarks(
        isEnabled: Bool,
    ) {
        setValue(
            value: isEnabled,
            key: .isDescriptionRemarks,
        )
    }

    public func getIsRemarksVisible() throws -> Bool {
        try getUserSettingsFlag(
            key: .isRemarksVisible,
        )
    }

    public func setIsRemarksVisible(
        isVisible: Bool,
    ) {
        setValue(
            value: isVisible,
            key: .isRemarksVisible,
        )
    }

    public func getUserEmail() throws -> String? {
        try getString(
            key: .userEmail,
        )
    }

    public func setUserEmail(
        value: String?,
    ) {
        if let value {
            setValue(
                value: value,
                key: .userEmail,
            )
        } else {
            removeValue(
                key: .userEmail,
            )
        }
    }

    public func getIsNeedPatientConsent() throws -> Bool {
        try getUserSettingsFlag(
            key: .isNeedPatientConsent,
        )
    }

    public func setIsNeedPatientConsent(
        isNeedPatientConsent: Bool,
    ) {
        setValue(
            value: isNeedPatientConsent,
            key: .isNeedPatientConsent,
        )
    }

    public func getIsRecommendationsIncluded() throws -> Bool {
        guard defaults.object(
            forKey: DKeyValueKey.isRecommendationsIncluded.rawValue,
        ) != nil else {
            return true
        }
        return try getBool(
            key: .isRecommendationsIncluded,
        )
    }

    public func setIsRecommendationsIncluded(
        isIncluded: Bool,
    ) {
        setValue(
            value: isIncluded,
            key: .isRecommendationsIncluded,
        )
    }

    private func getBool(
        key: DKeyValueKey,
    ) throws -> Bool {
        guard let value = defaults.object(
            forKey: key.rawValue,
        ) else {
            return false
        }
        guard let number = value as? NSNumber, CFGetTypeID(
            number,
        ) == CFBooleanGetTypeID() else {
            throw CocoaError(
                .coderReadCorrupt,
            )
        }
        return number.boolValue
    }

    private func getString(
        key: DKeyValueKey,
    ) throws -> String? {
        guard let value = defaults.object(
            forKey: key.rawValue,
        ) else {
            return nil
        }
        guard let text = value as? String else {
            throw CocoaError(
                .coderReadCorrupt,
            )
        }
        return text
    }

    private func getDouble(
        key: DKeyValueKey,
    ) throws -> Double? {
        guard let value = defaults.object(
            forKey: key.rawValue,
        ) else {
            return nil
        }
        guard let number = value as? NSNumber, CFGetTypeID(
            number,
        ) != CFBooleanGetTypeID(), number.doubleValue.isFinite else {
            throw CocoaError(
                .coderReadCorrupt,
            )
        }
        return number.doubleValue
    }

    private func setValue(
        value: some Any,
        key: DKeyValueKey,
    ) {
        defaults.set(
            value,
            forKey: key.rawValue,
        )
    }

    private func removeValue(
        key: DKeyValueKey,
    ) {
        defaults.removeObject(
            forKey: key.rawValue,
        )
    }

    private func date(
        for key: DKeyValueKey,
    ) throws -> Date? {
        guard let interval = try getDouble(
            key: key,
        ) else {
            return nil
        }
        return Date(
            timeIntervalSince1970: interval,
        )
    }

    private func getUserSettingsFlag(
        key: DKeyValueKey,
    ) throws -> Bool {
        guard defaults.object(
            forKey: key.rawValue,
        ) != nil else {
            return true
        }
        return try getBool(
            key: key,
        )
    }
}
