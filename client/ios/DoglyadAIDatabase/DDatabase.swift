import CoreFoundation
import Foundation
import SwiftData

public final class DDatabase: DDatabaseProtocol {
    static let reportModels: [any PersistentModel.Type] = [
        UltrasoundExaminationReportDB.self,
        UltrasoundExaminationDataDB.self,
        SettingsAIDB.self,
        UltrasoundExaminationScanPhotoDB.self,
        UltrasoundExaminationModelReportDB.self,
        UltrasoundExaminationPhotoRemarksDB.self,
        UltrasoundExaminationPhotoRemarkPointDB.self,
        UltrasoundReportGenerationDB.self,
    ]
    static let draftModels: [any PersistentModel.Type] = [
        UltrasoundExaminationDraftDB.self,
        UltrasoundExaminationDraftPhotoDB.self,
    ]
    static let clinicalModels = reportModels + [UltrasoundExaminationTemplateDB.self] + draftModels
    private static let appliedResetKey = "DoglyadAI.appliedClinicalResetID"
    private let defaultsLock = NSLock()
    private let defaults: UserDefaults
    let container: ModelContainer
    public let examinationReports: DExaminationReportsStore
    public let examinationTemplates: DExaminationTemplatesStore
    public let examinationDraft: DExaminationDraftStore

    public convenience init(
        defaults: UserDefaults = .standard,
        isStoredInMemoryOnly: Bool = false,
    ) throws {
        let schema = Schema(
            Self.clinicalModels + [ClinicalDataResetDB.self],
        )
        try self.init(
            defaults: defaults,
            container: ModelContainer(
                for: schema,
                configurations: ModelConfiguration(
                    schema: schema,
                    isStoredInMemoryOnly: isStoredInMemoryOnly,
                ),
            ),
        )
    }

    init(
        defaults: UserDefaults,
        container: ModelContainer,
    ) throws {
        self.defaults = defaults
        self.container = container
        let draftStore = DExaminationDraftStore(
            modelContainer: container,
        )
        examinationReports = DExaminationReportsStore(
            sharing: draftStore,
        )
        examinationTemplates = DExaminationTemplatesStore(
            sharing: draftStore,
        )
        examinationDraft = draftStore
        if let reset = try ModelContext(
            container,
        ).fetch(
            FetchDescriptor<ClinicalDataResetDB>(),
        ).first {
            finishPreferenceReset(
                id: reset.id,
            )
        }
    }

    public func clearAll() async throws {
        try await clearAll(
            draftStore: examinationDraft,
            save: {
                try $0.save()
            },
        )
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
        defaultsLock.withLock {
            defaults.set(
                documentDate.timeIntervalSince1970,
                forKey: DKeyValueKey.acceptedLegalDocumentDate.rawValue,
            )
            defaults.set(
                acceptedAt.timeIntervalSince1970,
                forKey: DKeyValueKey.legalAcceptedAt.rawValue,
            )
        }
    }

    public func getSettingsAIData() throws -> Data? {
        guard let value = value(
            for: .settingsAI,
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
        guard let value = value(
            for: .recentUltrasoundExaminationTypeIds,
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
        try getBool(
            key: .isPhotoRemarks,
            defaultValue: true,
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
        try getBool(
            key: .isDescriptionRemarks,
            defaultValue: true,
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
        try getBool(
            key: .isRemarksVisible,
            defaultValue: true,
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
        try getBool(
            key: .isNeedPatientConsent,
            defaultValue: true,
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
        try getBool(
            key: .isRecommendationsIncluded,
            defaultValue: true,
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

    func clearAll(
        draftStore: isolated DExaminationDraftStore,
        save: @Sendable (ModelContext) throws -> Void,
    ) throws {
        let context = try ModelContext.prepareDeletion(
            of: Self.clinicalModels,
            in: draftStore.modelContainer,
        )
        let id = UUID()
        if let reset = try context.fetch(
            FetchDescriptor<ClinicalDataResetDB>(),
        ).first {
            reset.id = id
        } else {
            context.insert(
                ClinicalDataResetDB(
                    id: id,
                ),
            )
        }
        try save(
            context,
        )
        finishPreferenceReset(
            id: id,
        )
        draftStore.advanceGeneration()
    }

    private func finishPreferenceReset(
        id: UUID,
    ) {
        defaultsLock.withLock {
            guard defaults.string(
                forKey: Self.appliedResetKey,
            ) != id.uuidString else {
                return
            }
            for key in DKeyValueKey.allCases {
                defaults.removeObject(
                    forKey: key.rawValue,
                )
            }
            defaults.set(
                id.uuidString,
                forKey: Self.appliedResetKey,
            )
        }
    }

    private func value(
        for key: DKeyValueKey,
    ) -> Any? {
        defaultsLock.withLock {
            defaults.object(
                forKey: key.rawValue,
            )
        }
    }

    private func getBool(
        key: DKeyValueKey,
        defaultValue: Bool = false,
    ) throws -> Bool {
        guard let value = value(
            for: key,
        ) else {
            return defaultValue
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
        guard let value = value(
            for: key,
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
        guard let value = value(
            for: key,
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
        defaultsLock.withLock {
            defaults.set(
                value,
                forKey: key.rawValue,
            )
        }
    }

    private func removeValue(
        key: DKeyValueKey,
    ) {
        defaultsLock.withLock {
            defaults.removeObject(
                forKey: key.rawValue,
            )
        }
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
}
