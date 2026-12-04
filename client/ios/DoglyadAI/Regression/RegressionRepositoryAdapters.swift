#if DEBUG && DOGLYAD_REGRESSION
    import DoglyadAINetwork
    import DoglyadAINeuralModel
    import Foundation

    @MainActor
    enum RegressionRepositoryAdapters {
        static func prepareNavigation(
            on process: InitializationProcess,
        ) async throws {
            try RegressionFixtures.prepareSpeechStorage()
            if UserDefaults.standard.bool(
                forKey: "regressionResetLegalConsent",
            ) {
                try await process.sharedRepository!.acceptLegal(
                    documentDate: .distantPast,
                )
            }
        }

        static func install(
            on process: InitializationProcess,
        ) {
            guard !(process.templateRepository is RegressionTemplateRepository) else {
                return
            }
            let faults = RegressionRepositoryFaults()
            process.sharedRepository = RegressionSharedRepository(
                wrapped: process.sharedRepository!,
                faults: faults,
            )
            process.userSettingsRepository = RegressionUserSettingsRepository(
                wrapped: process.userSettingsRepository!,
                faults: faults,
            )
            process.settingsAIRepository = RegressionSettingsAIRepository(
                wrapped: process.settingsAIRepository!,
                faults: faults,
            )
            process.ultrasoundReportRepository = RegressionUltrasoundReportRepository(
                wrapped: process.ultrasoundReportRepository!,
                faults: faults,
            )
            process.ultrasoundDraftRepository = RegressionUltrasoundDraftRepository(
                wrapped: process.ultrasoundDraftRepository!,
                faults: faults,
            )
            process.templateRepository = RegressionTemplateRepository(
                wrapped: process.templateRepository!,
                faults: faults,
            )
            let model = process.applicationConfig!.ultrasound.examinationNeuralModel
            process.examinationNeuralModelFactory = DNeuralUltrasoundModelFactory(
                locale: process.language!.currentLocale,
                proposalPrompt: model.proposalPrompt,
                parameters: DNeuralGenerationParameters(
                    temperature: model.temperature,
                    maxTokens: model.maxTokens,
                    maxContextTokens: model.maxContextTokens,
                ),
                parseTranscript: process.ultrasoundReportRepository!.parseTranscript,
            )
        }
    }

    @MainActor
    final class RegressionRepositoryFaults {
        @TaskLocal static var module: String?
        private let operation = UserDefaults.standard.string(
            forKey: "regressionFault",
        ) ?? ""
        private let targetModule = UserDefaults.standard.string(
            forKey: "regressionFaultModule",
        ) ?? ""
        private var skip = UserDefaults.standard.integer(
            forKey: "regressionFaultAfter",
        )
        private let delayedOperation = UserDefaults.standard.string(
            forKey: "regressionDelay",
        ) ?? ""
        private let delaySeconds = max(
            5,
            min(
                30,
                UserDefaults.standard.integer(
                    forKey: "regressionDelaySeconds",
                ),
            ),
        )
        private var isDelayConsumed = false
        private var isConsumed = false

        init() {}

        func check(
            name: String,
        ) async throws {
            if !isDelayConsumed, name == delayedOperation {
                isDelayConsumed = true
                try await Task.sleep(
                    for: .seconds(
                        delaySeconds,
                    ),
                )
            }
            guard !isConsumed, name == operation else {
                return
            }
            guard targetModule.isEmpty || Self.module == targetModule else {
                return
            }
            if skip > 0 {
                skip -= 1
                return
            }
            isConsumed = true
            throw CocoaError(
                .fileWriteUnknown,
            )
        }
    }

    @MainActor
    final class RegressionSharedRepository: SharedRepositoryProtocol {
        private let wrapped: any SharedRepositoryProtocol
        private let faults: RegressionRepositoryFaults

        init(
            wrapped: any SharedRepositoryProtocol,
            faults: RegressionRepositoryFaults,
        ) {
            self.wrapped = wrapped
            self.faults = faults
        }

        func isOnBoardingCompleted() async throws -> Bool {
            try await faults.check(
                name: "sharedRepository.isOnBoardingCompleted",
            )
            return try await wrapped.isOnBoardingCompleted()
        }

        func setOnBoardingCompleted(
            isCompleted: Bool,
        ) async throws {
            try await faults.check(
                name: "sharedRepository.setOnBoardingCompleted",
            )
            return try await wrapped.setOnBoardingCompleted(
                isCompleted: isCompleted,
            )
        }

        func getAcceptedLegalDocumentDate() async throws -> Date? {
            try await faults.check(
                name: "sharedRepository.getAcceptedLegalDocumentDate",
            )
            return try await wrapped.getAcceptedLegalDocumentDate()
        }

        func getLegalAcceptedAt() async throws -> Date? {
            try await faults.check(
                name: "sharedRepository.getLegalAcceptedAt",
            )
            return try await wrapped.getLegalAcceptedAt()
        }

        func acceptLegal(
            documentDate: Date,
        ) async throws {
            try await faults.check(
                name: "sharedRepository.acceptLegal",
            )
            return try await wrapped.acceptLegal(
                documentDate: documentDate,
            )
        }
    }

    @MainActor
    final class RegressionUserSettingsRepository: UserSettingsRepositoryProtocol {
        private let wrapped: any UserSettingsRepositoryProtocol
        private let faults: RegressionRepositoryFaults

        init(
            wrapped: any UserSettingsRepositoryProtocol,
            faults: RegressionRepositoryFaults,
        ) {
            self.wrapped = wrapped
            self.faults = faults
        }

        func getIsPhotoRemarks() async throws -> Bool {
            try await faults.check(
                name: "userSettingsRepository.getIsPhotoRemarks",
            )
            return try await wrapped.getIsPhotoRemarks()
        }

        func setIsPhotoRemarks(
            isEnabled: Bool,
        ) async throws {
            try await faults.check(
                name: "userSettingsRepository.setIsPhotoRemarks",
            )
            return try await wrapped.setIsPhotoRemarks(
                isEnabled: isEnabled,
            )
        }

        func getIsDescriptionRemarks() async throws -> Bool {
            try await faults.check(
                name: "userSettingsRepository.getIsDescriptionRemarks",
            )
            return try await wrapped.getIsDescriptionRemarks()
        }

        func setIsDescriptionRemarks(
            isEnabled: Bool,
        ) async throws {
            try await faults.check(
                name: "userSettingsRepository.setIsDescriptionRemarks",
            )
            return try await wrapped.setIsDescriptionRemarks(
                isEnabled: isEnabled,
            )
        }

        func getIsRemarksVisible() async throws -> Bool {
            try await faults.check(
                name: "userSettingsRepository.getIsRemarksVisible",
            )
            return try await wrapped.getIsRemarksVisible()
        }

        func setIsRemarksVisible(
            isVisible: Bool,
        ) async throws {
            try await faults.check(
                name: "userSettingsRepository.setIsRemarksVisible",
            )
            return try await wrapped.setIsRemarksVisible(
                isVisible: isVisible,
            )
        }

        func getUserEmail() async throws -> String? {
            try await faults.check(
                name: "userSettingsRepository.getUserEmail",
            )
            return try await wrapped.getUserEmail()
        }

        func setUserEmail(
            email: String?,
        ) async throws {
            try await faults.check(
                name: "userSettingsRepository.setUserEmail",
            )
            return try await wrapped.setUserEmail(
                email: email,
            )
        }

        func getIsNeedPatientConsent() async throws -> Bool {
            try await faults.check(
                name: "userSettingsRepository.getIsNeedPatientConsent",
            )
            return try await wrapped.getIsNeedPatientConsent()
        }

        func setIsNeedPatientConsent(
            isNeedPatientConsent: Bool,
        ) async throws {
            try await faults.check(
                name: "userSettingsRepository.setIsNeedPatientConsent",
            )
            return try await wrapped.setIsNeedPatientConsent(
                isNeedPatientConsent: isNeedPatientConsent,
            )
        }

        func getIsRecommendationsIncluded() async throws -> Bool {
            try await faults.check(
                name: "userSettingsRepository.getIsRecommendationsIncluded",
            )
            return try await wrapped.getIsRecommendationsIncluded()
        }

        func setIsRecommendationsIncluded(
            isIncluded: Bool,
        ) async throws {
            try await faults.check(
                name: "userSettingsRepository.setIsRecommendationsIncluded",
            )
            return try await wrapped.setIsRecommendationsIncluded(
                isIncluded: isIncluded,
            )
        }

        func sendEmail(
            email: ReportEmail,
        ) async throws {
            try await faults.check(
                name: "userSettingsRepository.sendEmail",
            )
            return try await wrapped.sendEmail(
                email: email,
            )
        }
    }

    @MainActor
    final class RegressionSettingsAIRepository: SettingsAIRepositoryProtocol {
        private let wrapped: any SettingsAIRepositoryProtocol
        private let faults: RegressionRepositoryFaults

        init(
            wrapped: any SettingsAIRepositoryProtocol,
            faults: RegressionRepositoryFaults,
        ) {
            self.wrapped = wrapped
            self.faults = faults
        }

        func getSettings() async throws -> SettingsAI? {
            try await faults.check(
                name: "settingsAIRepository.getSettings",
            )
            return try await wrapped.getSettings()
        }

        func saveSettings(
            settings: SettingsAI,
        ) async throws {
            try await faults.check(
                name: "settingsAIRepository.saveSettings",
            )
            return try await wrapped.saveSettings(
                settings: settings,
            )
        }
    }

    @MainActor
    final class RegressionUltrasoundReportRepository: UltrasoundReportRepositoryProtocol {
        private let wrapped: any UltrasoundReportRepositoryProtocol
        private let faults: RegressionRepositoryFaults

        init(
            wrapped: any UltrasoundReportRepositoryProtocol,
            faults: RegressionRepositoryFaults,
        ) {
            self.wrapped = wrapped
            self.faults = faults
        }

        func prepareGeneration(
            request: UltrasoundReportGenerationRequest,
            photoOptions: ScanPhotoEncodingOptions,
        ) async throws -> Data {
            try await faults.check(
                name: "ultrasoundReportRepository.prepareGeneration",
            )
            return try await wrapped.prepareGeneration(
                request: request,
                photoOptions: photoOptions,
            )
        }

        func startGeneration(
            data: Data,
        ) async throws -> UltrasoundReportGenerationResponse {
            try await faults.check(
                name: "ultrasoundReportRepository.startGeneration",
            )
            return try await wrapped.startGeneration(
                data: data,
            )
        }

        func generation(
            id: UUID,
        ) async throws -> UltrasoundReportGenerationResponse {
            try await faults.check(
                name: "ultrasoundReportRepository.generation",
            )
            return try await wrapped.generation(
                id: id,
            )
        }

        func generationEvents(
            id: UUID,
        ) async throws -> AsyncThrowingStream<DServerEvent, Error> {
            try await faults.check(
                name: "ultrasoundReportRepository.generationEvents",
            )
            return try await wrapped.generationEvents(
                id: id,
            )
        }

        func cancelGeneration(
            id: UUID,
        ) async throws -> UltrasoundReportGenerationResponse {
            try await faults.check(
                name: "ultrasoundReportRepository.cancelGeneration",
            )
            return try await wrapped.cancelGeneration(
                id: id,
            )
        }

        func getSelectedExaminationTypeId() async throws -> String? {
            try await faults.check(
                name: "ultrasoundReportRepository.getSelectedExaminationTypeId",
            )
            return try await wrapped.getSelectedExaminationTypeId()
        }

        func setSelectedExaminationTypeId(
            id: String,
        ) async throws {
            try await faults.check(
                name: "ultrasoundReportRepository.setSelectedExaminationTypeId",
            )
            return try await wrapped.setSelectedExaminationTypeId(
                id: id,
            )
        }

        func getRecentExaminationTypeIds() async throws -> [String] {
            try await faults.check(
                name: "ultrasoundReportRepository.getRecentExaminationTypeIds",
            )
            return try await wrapped.getRecentExaminationTypeIds()
        }

        func setRecentExaminationTypeIds(
            ids: [String],
        ) async throws {
            try await faults.check(
                name: "ultrasoundReportRepository.setRecentExaminationTypeIds",
            )
            return try await wrapped.setRecentExaminationTypeIds(
                ids: ids,
            )
        }

        func recordRecentExaminationTypeId(
            id: String,
        ) async throws {
            try await faults.check(
                name: "ultrasoundReportRepository.recordRecentExaminationTypeId",
            )
            return try await wrapped.recordRecentExaminationTypeId(
                id: id,
            )
        }

        func getReports(
            limit: Int,
            offset: Int,
        ) async throws -> [UltrasoundExaminationReport] {
            try await faults.check(
                name: "ultrasoundReportRepository.getReports",
            )
            return try await wrapped.getReports(
                limit: limit,
                offset: offset,
            )
        }

        func interruptPendingGenerations() async throws {
            try await faults.check(
                name: "ultrasoundReportRepository.interruptPendingGenerations",
            )
            return try await wrapped.interruptPendingGenerations()
        }

        func getReportsCount() async throws -> Int {
            try await faults.check(
                name: "ultrasoundReportRepository.getReportsCount",
            )
            return try await wrapped.getReportsCount()
        }

        func setReport(
            report: UltrasoundExaminationReport,
        ) async throws {
            try await faults.check(
                name: "ultrasoundReportRepository.setReport",
            )
            return try await wrapped.setReport(
                report: report,
            )
        }

        func updateGeneratedReport(
            report: UltrasoundExaminationReport,
        ) async throws {
            try await faults.check(
                name: "ultrasoundReportRepository.updateGeneratedReport",
            )
            return try await wrapped.updateGeneratedReport(
                report: report,
            )
        }

        func updateReport(
            report: UltrasoundExaminationReport,
        ) async throws {
            try await faults.check(
                name: "ultrasoundReportRepository.updateReport",
            )
            return try await wrapped.updateReport(
                report: report,
            )
        }

        func clearAllReports() async throws {
            try await faults.check(
                name: "ultrasoundReportRepository.clearAllReports",
            )
            return try await wrapped.clearAllReports()
        }

        func clearAll() async throws {
            try await faults.check(
                name: "ultrasoundReportRepository.clearAll",
            )
            return try await wrapped.clearAll()
        }

        func parseAudio(
            audio: Data,
            selectedNeuralModelId: String,
            examinationTypeId: String,
        ) async throws -> UltrasoundAudioParseResponse {
            try await faults.check(
                name: "ultrasoundReportRepository.parseAudio",
            )
            return try await wrapped.parseAudio(
                audio: audio,
                selectedNeuralModelId: selectedNeuralModelId,
                examinationTypeId: examinationTypeId,
            )
        }

        func parseTranscript(
            selectedNeuralModelId: String,
            examinationTypeId: String,
            transcript: String,
        ) async throws -> DNeuralUltrasoundVoiceFormParseResponseDTO {
            try await faults.check(
                name: "ultrasoundReportRepository.parseTranscript",
            )
            return try await wrapped.parseTranscript(
                selectedNeuralModelId: selectedNeuralModelId,
                examinationTypeId: examinationTypeId,
                transcript: transcript,
            )
        }
    }

    @MainActor
    final class RegressionUltrasoundDraftRepository: UltrasoundDraftRepositoryProtocol {
        private let wrapped: any UltrasoundDraftRepositoryProtocol
        private let faults: RegressionRepositoryFaults

        init(
            wrapped: any UltrasoundDraftRepositoryProtocol,
            faults: RegressionRepositoryFaults,
        ) {
            self.wrapped = wrapped
            self.faults = faults
        }

        func getGeneration() -> Int {
            wrapped.getGeneration()
        }

        func getDraft() async throws -> UltrasoundExaminationDraft? {
            try await faults.check(
                name: "ultrasoundDraftRepository.getDraft",
            )
            return try await wrapped.getDraft()
        }

        func saveForm(
            generation: Int,
            form: UltrasoundExaminationDraftForm,
        ) async throws {
            try await faults.check(
                name: "ultrasoundDraftRepository.saveForm",
            )
            return try await wrapped.saveForm(
                generation: generation,
                form: form,
            )
        }

        func savePhotos(
            generation: Int,
            photos: [UltrasoundExaminationScanPhoto],
            currentForm: UltrasoundExaminationDraftForm,
        ) async throws {
            try await faults.check(
                name: "ultrasoundDraftRepository.savePhotos",
            )
            return try await wrapped.savePhotos(
                generation: generation,
                photos: photos,
                currentForm: currentForm,
            )
        }

        func clearDraft(
            generation: Int,
        ) async throws {
            try await faults.check(
                name: "ultrasoundDraftRepository.clearDraft",
            )
            return try await wrapped.clearDraft(
                generation: generation,
            )
        }
    }

    @MainActor
    final class RegressionTemplateRepository: TemplateRepositoryProtocol {
        private let wrapped: any TemplateRepositoryProtocol
        private let faults: RegressionRepositoryFaults

        init(
            wrapped: any TemplateRepositoryProtocol,
            faults: RegressionRepositoryFaults,
        ) {
            self.wrapped = wrapped
            self.faults = faults
        }

        func getSelectedTemplateId() async throws -> UUID? {
            try await faults.check(
                name: "templateRepository.getSelectedTemplateId",
            )
            return try await wrapped.getSelectedTemplateId()
        }

        func setSelectedTemplateId(
            id: UUID,
        ) async throws {
            try await faults.check(
                name: "templateRepository.setSelectedTemplateId",
            )
            return try await wrapped.setSelectedTemplateId(
                id: id,
            )
        }

        func clearSelectedTemplateId() async throws {
            try await faults.check(
                name: "templateRepository.clearSelectedTemplateId",
            )
            return try await wrapped.clearSelectedTemplateId()
        }

        func getReadyMadeTemplates() async throws -> [UltrasoundExaminationReadyMadeTemplate] {
            try await faults.check(
                name: "templateRepository.getReadyMadeTemplates",
            )
            if UserDefaults.standard.bool(
                forKey: "regressionEmptyReadyMadeTemplates",
            ) {
                return []
            }
            return try await wrapped.getReadyMadeTemplates()
        }

        func getTemplates(
            ultrasoundExaminationTypesById: [String: UltrasoundExaminationType],
        ) async throws -> [UltrasoundExaminationTemplate] {
            try await faults.check(
                name: "templateRepository.getTemplates",
            )
            return try await wrapped.getTemplates(
                ultrasoundExaminationTypesById: ultrasoundExaminationTypesById,
            )
        }

        func getTemplate(
            id: UUID,
            ultrasoundExaminationTypesById: [String: UltrasoundExaminationType],
        ) async throws -> UltrasoundExaminationTemplate? {
            try await faults.check(
                name: "templateRepository.getTemplate",
            )
            return try await wrapped.getTemplate(
                id: id,
                ultrasoundExaminationTypesById: ultrasoundExaminationTypesById,
            )
        }

        func saveTemplate(
            template: UltrasoundExaminationTemplate,
        ) async throws {
            try await faults.check(
                name: "templateRepository.saveTemplate",
            )
            return try await wrapped.saveTemplate(
                template: template,
            )
        }

        func deleteTemplate(
            id: UUID,
        ) async throws {
            try await faults.check(
                name: "templateRepository.deleteTemplate",
            )
            return try await wrapped.deleteTemplate(
                id: id,
            )
        }
    }

#endif
