import Combine
import DoglyadAINetwork
import Foundation
import Handler

@MainActor
final class UltrasoundRootViewModel: DStateViewModel<any UltrasoundRootStateProtocol> {
    @Published var neuralModel: UltrasoundExaminationNeuralModel
    @Published var isMarkdown: Bool
    @Published var temperature: Double
    @Published var maxTokens: Int
    @Published var transcriberType: TranscriberType
    @Published var transcriptParserType: TranscriptParserType
    @Published var template: UltrasoundExaminationTemplate?
    @Published var userEmail: String?
    @Published var isNeedPatientConsent: Bool
    @Published var isRecommendationsIncluded: Bool
    @Published var isPhotoRemarks: Bool
    @Published var isDescriptionRemarks: Bool
    let reportGenerations: ReportGenerationController
    private let container: DependencyContainer
    private let changes = PassthroughSubject<Void, Never>()
    private var templateTask: Task<Void, Never>?

    init(
        container: DependencyContainer,
    ) {
        let config = container.applicationConfig.ultrasound
        let reportGenerations = ReportGenerationController(
            repository: container.ultrasoundReportRepository,
            photoOptions: ScanPhotoEncodingOptions(
                resizeMaxDimension: config.scanPhotoResizeMaxDimension,
                compressionQuality: config.scanPhotoCompressionQuality,
            ),
        )

        let settings = container.initialSettingsAI
        neuralModel = settings.selectedNeuralModelId.flatMap {
            container.ultrasoundExaminationNeuralModelsById[
                $0,
            ]
        }
            ?? container.ultrasoundExaminationNeuralModelDefault
        isMarkdown = settings.isMarkdown
        temperature = settings.temperature ?? container.applicationConfig.ultrasound.neuralModel.temperature
        maxTokens = settings.maxTokens ?? container.applicationConfig.ultrasound.neuralModel.maxTokens
        transcriberType = settings.transcriberType
        transcriptParserType = settings.transcriptParserType
        template = nil
        let userSettings = container.initialUserSettings
        userEmail = userSettings.email
        isNeedPatientConsent = userSettings.isNeedPatientConsent
        isRecommendationsIncluded = userSettings.isRecommendationsIncluded
        isPhotoRemarks = userSettings.isPhotoRemarks
        isDescriptionRemarks = userSettings.isDescriptionRemarks
        self.reportGenerations = reportGenerations
        self.container = container

        super.init(
            state: UltrasoundRootInitialState(),
        )
    }

    var storedSettingsAI: SettingsAI {
        SettingsAI(
            transcriberType: transcriberType,
            transcriptParserType: transcriptParserType,
            selectedNeuralModelId: neuralModel.id,
            isMarkdown: isMarkdown,
            temperature: temperature,
            maxTokens: maxTokens,
        )
    }

    func observeChanges(
        observer: @escaping () -> Void,
    ) -> AnyCancellable {
        changes.sink { _ in
            observer()
        }
    }

    func onAppear() {
        guard templateTask == nil else {
            return
        }
        templateTask = handle {
            let repository = self.container.templateRepository
            guard let id = try await repository.getSelectedTemplateId() else {
                return nil as UltrasoundExaminationTemplate?
            }
            let template = try await repository.getTemplate(
                id: id,
                ultrasoundExaminationTypesById: self.container.ultrasoundExaminationTypesById,
            )
            guard try await repository.getSelectedTemplateId() == id else {
                return self.template
            }
            if template == nil {
                try await repository.clearSelectedTemplateId()
            }
            return template
        } onDefer: {
            self.templateTask = nil
        } onMainSuccess: { template in
            guard !Task.isCancelled else {
                return
            }
            self.template = template
            self.changes.send()
        }
    }

    func saveUserSettings(
        userEmail: String?,
        isNeedPatientConsent: Bool,
        isRecommendationsIncluded: Bool,
        isPhotoRemarks: Bool,
        isDescriptionRemarks: Bool,
    ) async throws {
        let repository = container.userSettingsRepository
        try await repository.setUserEmail(
            email: userEmail,
        )
        try await repository.setIsRecommendationsIncluded(
            isIncluded: isRecommendationsIncluded,
        )
        try await repository.setIsPhotoRemarks(
            isEnabled: isPhotoRemarks,
        )
        try await repository.setIsDescriptionRemarks(
            isEnabled: isDescriptionRemarks,
        )
        try await repository.setIsNeedPatientConsent(
            isNeedPatientConsent: isNeedPatientConsent,
        )
        self.userEmail = userEmail
        self.isNeedPatientConsent = isNeedPatientConsent
        self.isRecommendationsIncluded = isRecommendationsIncluded
        self.isPhotoRemarks = isPhotoRemarks
        self.isDescriptionRemarks = isDescriptionRemarks
        changes.send()
    }

    func saveIsNeedPatientConsent(
        isNeedPatientConsent: Bool,
    ) async throws {
        try await container.userSettingsRepository.setIsNeedPatientConsent(
            isNeedPatientConsent: isNeedPatientConsent,
        )
        self.isNeedPatientConsent = isNeedPatientConsent
        changes.send()
    }

    func saveNeuralModel(
        model: UltrasoundExaminationNeuralModel,
    ) async throws {
        try await container.settingsAIRepository.saveSettings(
            settings: SettingsAI(
                transcriberType: transcriberType,
                transcriptParserType: transcriptParserType,
                selectedNeuralModelId: model.id,
                isMarkdown: isMarkdown,
                temperature: temperature,
                maxTokens: maxTokens,
            ),
        )
        neuralModel = model
        changes.send()
    }

    func selectTemplate(
        template: UltrasoundExaminationTemplate,
    ) async throws {
        try await container.templateRepository.setSelectedTemplateId(
            id: template.id,
        )
        self.template = template
        changes.send()
    }

    func resetTemplate() async throws {
        try await container.templateRepository.clearSelectedTemplateId()
        template = nil
        changes.send()
    }

    func saveSettingsAI(
        transcriberType: TranscriberType,
        transcriptParserType: TranscriptParserType,
        isMarkdown: Bool,
        temperature: Double?,
        maxTokens: Int?,
    ) async throws {
        let settings = SettingsAI(
            transcriberType: transcriberType,
            transcriptParserType: transcriptParserType,
            selectedNeuralModelId: neuralModel.id,
            isMarkdown: isMarkdown,
            temperature: temperature ?? self.temperature,
            maxTokens: maxTokens ?? self.maxTokens,
        )
        try await container.settingsAIRepository.saveSettings(
            settings: settings,
        )
        self.isMarkdown = settings.isMarkdown
        self.temperature = settings.temperature ?? self.temperature
        self.maxTokens = settings.maxTokens ?? self.maxTokens
        self.transcriberType = settings.transcriberType
        self.transcriptParserType = settings.transcriptParserType
        changes.send()
    }

    func saveTemplate(
        template: UltrasoundExaminationTemplate,
        onChanged: @escaping () -> Void = {},
    ) async throws {
        try await container.templateRepository.saveTemplate(
            template: template,
        )
        if self.template?.id == template.id {
            self.template = template
        }
        changes.send()
        onChanged()
    }

    func deleteTemplate(
        id: UUID,
        onChanged: @escaping () -> Void = {},
    ) async throws {
        try await container.templateRepository.deleteTemplate(
            id: id,
        )
        let selectedId = try await container.templateRepository.getSelectedTemplateId()
        if template?.id == id || selectedId == id {
            try await container.templateRepository.clearSelectedTemplateId()
            template = nil
        }
        changes.send()
        onChanged()
    }

    func onClinicalDataCleared(
        isAll: Bool,
    ) async {
        await reportGenerations.stopAll()
        reportGenerations.clearMemory()
        guard isAll else {
            return
        }
        templateTask?.cancel()
        await templateTask?.value
        templateTask = nil
        template = nil
        neuralModel = container.ultrasoundExaminationNeuralModelDefault
        isMarkdown = false
        temperature = container.applicationConfig.ultrasound.neuralModel.temperature
        maxTokens = container.applicationConfig.ultrasound.neuralModel.maxTokens
        transcriberType = .whisperKit
        transcriptParserType = .server
        userEmail = nil
        isNeedPatientConsent = true
        isRecommendationsIncluded = true
        isPhotoRemarks = true
        isDescriptionRemarks = true
        changes.send()
    }
}
