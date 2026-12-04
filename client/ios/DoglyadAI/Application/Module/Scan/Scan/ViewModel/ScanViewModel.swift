import Combine
import DoglyadAICamera
import DoglyadAINetwork
import DoglyadAINeuralModel
import DoglyadAIUI
import Foundation
import Handler
import NestedObservableObject
import Router
import SwiftUI
import UIKit

@MainActor
final class ScanViewModel: DModuleViewModel<any ScanStateProtocol>, DTextFieldFocusValidatingProtocol, DraftableProtocol {
    @Published var ultrasoundExaminationType: UltrasoundExaminationType
    @Published var photos: [UltrasoundExaminationScanPhoto] = []
    @Published var focus: ScanFocus? = nil
    @NestedObservableObject var examinationNumberTextController: DTextFieldController
    @NestedObservableObject var patientNameTextController: DTextFieldController
    @Published var patientGender = PatientGender.male
    @Published var patientDateOfBirth: Date = .init()
    @NestedObservableObject var patientHeightCMTextController: DTextFieldController
    @NestedObservableObject var patientWeightKGTextController: DTextFieldController
    @NestedObservableObject var patientComplaintsTextController: DTextFieldController
    @NestedObservableObject var examinationDescriptionTextController: DTextFieldController
    @Published var isPatientPreparedForExamination = true
    @Published var neuralModel: UltrasoundExaminationNeuralModel
    @Published var template: UltrasoundExaminationTemplate?
    let environmentType: EnvironmentType
    private let config: UltrasoundConfig
    private(set) var draftRestorationTask: Task<Void, Never>?
    private var draftRestorationChangedFields = Set<PartialKeyPath<ScanViewModel>>()
    private var draftRestorationCancellables = Set<AnyCancellable>()
    private let messager: DMessager
    private let observeExaminationChanges: (@escaping () -> Void) -> AnyCancellable
    private let getSelectedTemplate: () -> UltrasoundExaminationTemplate?
    private let onTemplateSelected: (UltrasoundExaminationTemplate) async throws -> Void
    private let onTemplateReset: () async throws -> Void
    private let getNeuralModel: () -> UltrasoundExaminationNeuralModel
    private let onNeuralModelSelected: (UltrasoundExaminationNeuralModel) async throws -> Void
    private let onStartReportGeneration: (UltrasoundExaminationRequest) async throws -> UltrasoundExaminationReport
    private let draftGeneration: Int
    let draftAutosaver = DraftAutosaver<UltrasoundExaminationDraftForm>(
        delay: .seconds(
            1,
        ),
    )
    private var draftPhotosCancellable: AnyCancellable?
    private var draftLifecycleCancellable: AnyCancellable?
    private var cameraController: DCameraControllerFactory.Controller?
    private var examinationObservation: AnyCancellable?

    init(
        container: DependencyContainer,
        messager: DMessager,
        router: DRouter,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
        observeExaminationChanges: @escaping (@escaping () -> Void) -> AnyCancellable,
        getSelectedTemplate: @escaping () -> UltrasoundExaminationTemplate?,
        onTemplateSelected: @escaping (UltrasoundExaminationTemplate) async throws -> Void,
        onTemplateReset: @escaping () async throws -> Void,
        getNeuralModel: @escaping () -> UltrasoundExaminationNeuralModel,
        onNeuralModelSelected: @escaping (UltrasoundExaminationNeuralModel) async throws -> Void,
        onStartReportGeneration: @escaping (UltrasoundExaminationRequest) async throws -> UltrasoundExaminationReport,
    ) {
        ultrasoundExaminationType = container.ultrasoundExaminationTypeDefault

        _examinationNumberTextController = NestedObservableObject(
            wrappedValue: DTextFieldController(
                isRequired: true,
                formatters: [
                    DTextFieldMaxLengthFormatter(
                        maxLength: container.applicationConfig.scan.examinationNumberMaxLength,
                    ),
                ],
                validators: [
                    DTextFieldLengthValidator(
                        validRange: 0 ... container.applicationConfig.scan.examinationNumberMaxLength,
                        invalidValueErrorText: container.l10n.text(
                            key: .errorFieldLengthExceededDescription,
                            values: [.maxLength: String(
                                container.applicationConfig.scan.examinationNumberMaxLength,
                            )],
                        ),
                    ),
                ],
            ),
        )
        _patientNameTextController = NestedObservableObject(
            wrappedValue: DTextFieldController(
                isRequired: true,
                formatters: [
                    DTextFieldMaxLengthFormatter(
                        maxLength: container.applicationConfig.scan.patientNameMaxLength,
                    ),
                ],
                validators: [
                    DTextFieldLengthValidator(
                        validRange: 0 ... container.applicationConfig.scan.patientNameMaxLength,
                        invalidValueErrorText: container.l10n.text(
                            key: .errorFieldLengthExceededDescription,
                            values: [.maxLength: String(
                                container.applicationConfig.scan.patientNameMaxLength,
                            )],
                        ),
                    ),
                ],
            ),
        )
        _patientHeightCMTextController = NestedObservableObject(
            wrappedValue: DTextFieldController(
                formatters: [
                    DTextFieldDecimalFormatter(),
                    DTextFieldMaxLengthFormatter(
                        maxLength: container.applicationConfig.scan.patientHeightCMMaxLength,
                    ),
                ],
                validators: [
                    DTextFieldDoubleRangeValidator(
                        validRange: Double.leastNonzeroMagnitude ... Double.greatestFiniteMagnitude,
                        invalidValueErrorText: String(
                            localized: container.l10n[
                                .errorInvalidPatientHeightDescription,
                            ],
                        ),
                    ),
                    DTextFieldLengthValidator(
                        validRange: 0 ... container.applicationConfig.scan.patientHeightCMMaxLength,
                        invalidValueErrorText: container.l10n.text(
                            key: .errorFieldLengthExceededDescription,
                            values: [.maxLength: String(
                                container.applicationConfig.scan.patientHeightCMMaxLength,
                            )],
                        ),
                    ),
                ],
            ),
        )
        _patientWeightKGTextController = NestedObservableObject(
            wrappedValue: DTextFieldController(
                formatters: [
                    DTextFieldDecimalFormatter(),
                    DTextFieldMaxLengthFormatter(
                        maxLength: container.applicationConfig.scan.patientWeightKGMaxLength,
                    ),
                ],
                validators: [
                    DTextFieldDoubleRangeValidator(
                        validRange: Double.leastNonzeroMagnitude ... Double.greatestFiniteMagnitude,
                        invalidValueErrorText: String(
                            localized: container.l10n[
                                .errorInvalidPatientWeightDescription,
                            ],
                        ),
                    ),
                    DTextFieldLengthValidator(
                        validRange: 0 ... container.applicationConfig.scan.patientWeightKGMaxLength,
                        invalidValueErrorText: container.l10n.text(
                            key: .errorFieldLengthExceededDescription,
                            values: [.maxLength: String(
                                container.applicationConfig.scan.patientWeightKGMaxLength,
                            )],
                        ),
                    ),
                ],
            ),
        )
        _patientComplaintsTextController = NestedObservableObject(
            wrappedValue: DTextFieldController(
                formatters: [
                    DTextFieldMaxLengthFormatter(
                        maxLength: container.applicationConfig.scan.patientComplaintsMaxLength,
                    ),
                ],
                validators: [
                    DTextFieldLengthValidator(
                        validRange: 0 ... container.applicationConfig.scan.patientComplaintsMaxLength,
                        invalidValueErrorText: container.l10n.text(
                            key: .errorFieldLengthExceededDescription,
                            values: [.maxLength: String(
                                container.applicationConfig.scan.patientComplaintsMaxLength,
                            )],
                        ),
                    ),
                ],
            ),
        )
        _examinationDescriptionTextController = NestedObservableObject(
            wrappedValue: DTextFieldController(
                isRequired: true,
                formatters: [
                    DTextFieldMaxLengthFormatter(
                        maxLength: container.applicationConfig.scan.examinationDescriptionMaxLength,
                    ),
                ],
                validators: [
                    DTextFieldLengthValidator(
                        validRange: 0 ... container.applicationConfig.scan.examinationDescriptionMaxLength,
                        invalidValueErrorText: container.l10n.text(
                            key: .errorFieldLengthExceededDescription,
                            values: [.maxLength: String(
                                container.applicationConfig.scan.examinationDescriptionMaxLength,
                            )],
                        ),
                    ),
                ],
            ),
        )

        neuralModel = getNeuralModel()
        template = getSelectedTemplate()
        environmentType = container.environment.type
        config = container.applicationConfig.ultrasound
        self.messager = messager
        self.observeExaminationChanges = observeExaminationChanges
        self.getSelectedTemplate = getSelectedTemplate
        self.onTemplateSelected = onTemplateSelected
        self.onTemplateReset = onTemplateReset
        self.getNeuralModel = getNeuralModel
        self.onNeuralModelSelected = onNeuralModelSelected
        self.onStartReportGeneration = onStartReportGeneration
        draftGeneration = container.ultrasoundDraftRepository.getGeneration()

        super.init(
            state: ScanInitialState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .screen(
                .scan,
            ),
        )
        _ = examinationNumberTextController
        _ = patientNameTextController
        _ = patientHeightCMTextController
        _ = patientWeightKGTextController
        _ = patientComplaintsTextController
        _ = examinationDescriptionTextController
    }

    var isPhotoLimitReached: Bool {
        photos.count >= photoMaxCount
    }

    var isTemplateCompatible: Bool {
        template.map {
            $0.ultrasoundExaminationType.id == ultrasoundExaminationType.id
        } ?? true
    }

    var photoMaxCount: Int {
        config.scanPhotoMaxNumber
    }

    var selectedNeuralModelTitle: String {
        neuralModel.title
    }

    private var defaultPatientDateOfBirth: Date {
        Calendar.current.date(
            byAdding: .year,
            value: -config.defaultPatientDateOfBirthGap,
            to: Date(),
        )!
    }

    var focusList: [DTextFieldFocusValidationItem<ScanFocus>] {
        [
            DTextFieldFocusValidationItem(
                focus: .examinationNumber,
                inputTextController: examinationNumberTextController,
            ),
            DTextFieldFocusValidationItem(
                focus: .patientName,
                inputTextController: patientNameTextController,
            ),
            DTextFieldFocusValidationItem(
                focus: .patientHeightCM,
                inputTextController: patientHeightCMTextController,
            ),
            DTextFieldFocusValidationItem(
                focus: .patientWeightKG,
                inputTextController: patientWeightKGTextController,
            ),
            DTextFieldFocusValidationItem(
                focus: .patientComplaints,
                inputTextController: patientComplaintsTextController,
            ),
            DTextFieldFocusValidationItem(
                focus: .examinationDescription,
                inputTextController: examinationDescriptionTextController,
            ),
        ]
    }

    var isPreviousFieldFocusable: Bool {
        switch focus {
        case .examinationNumber, .none:
            false
        case .patientName, .patientHeightCM, .patientWeightKG, .patientComplaints, .examinationDescription:
            true
        }
    }

    var isNextFieldFocusable: Bool {
        switch focus {
        case .examinationNumber, .patientName, .patientHeightCM, .patientWeightKG, .patientComplaints:
            true
        case .examinationDescription, .none:
            false
        }
    }

    var speechButtonBadge: DButtonBadgeData? {
        switch subscriptionAvailability(
            of: .formCompletionViaMicrophone,
        ) {
        case .offered:
            DButtonBadgeData(
                title: l10n[
                    .subscriptionProLabel,
                ],
                isShimmering: true,
            )
        case .available, .unavailable:
            nil
        }
    }

    var patientAge: Int {
        Calendar.current.dateComponents(
            [.year],
            from: patientDateOfBirth,
            to: Date(),
        ).year ?? 0
    }

    private var ultrasoundConfig: UltrasoundConfig {
        container.applicationConfig.ultrasound
    }

    private var gallerySelectionLimit: Int {
        max(
            photoMaxCount - photos.count,
            0,
        )
    }

    private enum DraftInitializationResult {
        case draft(UltrasoundExaminationDraft)
        case defaults(reportsCount: Int?)
    }

    override func onInit() {
        startExaminationObservation()
        startDraftLifecycleObservation()
        loadInitialDraft()
    }

    override func onReappear() {
        startExaminationObservation()
        onResume()
    }

    override func onDisappear() {
        super.onDisappear()
        examinationObservation?.cancel()
        examinationObservation = nil
        switch state {
        case _ as ScanGenerationLoadingState:
            emit(
                newState: ScanInitialState(),
            )
        default: break
        }
    }

    func onBackground() {
        let backgroundTask = UIApplication.shared.beginBackgroundTask()
        handle {
            await self.draftRestorationTask?.value
            await self.operationTask?.value
            self.flushPendingDraftSave()
            try await self.waitForPendingDraftSave()
        } onDefer: {
            guard backgroundTask != .invalid else {
                return
            }

            UIApplication.shared.endBackgroundTask(
                backgroundTask,
            )
        }
    }

    func onResume() {
        #if DEBUG
            guard !isPreviewSnapshot else {
                return
            }
        #endif
        switch state {
        case _ as ScanInitializationErrorState: loadInitialDraft()
        default: break
        }
    }

    func onTapSettings() {
        analytics.buttonTapped(
            button: .scanSettings,
        )
        coordinator.screen(
            screen: .menu,
        )
    }

    func onTapUltrasoundExaminationType() {
        analytics.buttonTapped(
            button: .scanUltrasoundExaminationType,
        )
        coordinator.sheet(
            sheet: .selectUltrasoundExaminationType,
            arguments: SelectUltrasoundExaminationTypeArguments(
                currentValue: ultrasoundExaminationType,
                onSelected: { [weak self] selectedType in
                    guard let self else {
                        return
                    }
                    guard ultrasoundExaminationType != selectedType else {
                        return
                    }

                    try await container.ultrasoundReportRepository.setSelectedExaminationTypeId(
                        id: selectedType.id,
                    )
                    guard !Task.isCancelled else {
                        return
                    }
                    animate {
                        self.ultrasoundExaminationType = selectedType
                    }
                },
            ),
        )
    }

    func onTapToolbarUp() {
        switch focus {
        case .examinationNumber, .none:
            break
        case .patientName:
            focus = .examinationNumber
        case .patientHeightCM:
            focus = .patientName
        case .patientWeightKG:
            focus = .patientHeightCM
        case .patientComplaints:
            focus = .patientWeightKG
        case .examinationDescription:
            focus = .patientComplaints
        }
    }

    func onTapToolbarDown() {
        switch focus {
        case .examinationNumber:
            focus = .patientName
        case .patientName:
            focus = .patientHeightCM
        case .patientHeightCM:
            focus = .patientWeightKG
        case .patientWeightKG:
            focus = .patientComplaints
        case .patientComplaints:
            focus = .examinationDescription
        case .examinationDescription, .none:
            break
        }
    }

    func onFocusChanged(
        newFocus: ScanFocus?,
    ) {
        focus = newFocus
    }

    func unfocus() {
        focus = nil
    }

    func onTapImport() {
        switch (state, isPhotoLimitReached) {
        case (_ as ScanGenerationLoadingState, _), (_, true): return
        default: break
        }

        analytics.buttonTapped(
            button: .scanImport,
        )
        unfocus()
        coordinator.sheet(
            sheet: .importMedia,
            arguments: ImportMediaArguments(
                onTapCamera: { [weak self] in
                    self?.onTapCamera()
                },
                onTapGallery: { [weak self] in
                    self?.onTapGallery()
                },
            ),
        )
    }

    func onTapPhoto(
        photo: UltrasoundExaminationScanPhoto,
    ) {
        coordinator.screen(
            screen: .photoView,
            arguments: PhotoViewArguments(
                getPhotos: { [weak self] in
                    self?.photos ?? []
                },
                observePhotoChanges: { [weak self] observer in
                    self?.$photos.sink { photos in
                        observer(
                            photos,
                            [],
                        )
                    } ?? AnyCancellable {}
                },
                initialPhotoID: photo.id,
                onDelete: { [weak self] photo in
                    self?.onTapDeletePhoto(
                        photo: photo,
                    )
                },
            ),
        )
    }

    func onTapDeletePhoto(
        photo: UltrasoundExaminationScanPhoto,
    ) {
        guard let index = photos.firstIndex(
            of: photo,
        ) else {
            return
        }

        analytics.buttonTapped(
            button: .scanDeletePhoto,
            parameters: AnalyticsParameters(
                values: [
                    .itemCount: .int(
                        photos.count,
                    ),
                ],
            ),
        )
        animate {
            _ = self.photos.remove(
                at: index,
            )
        }
    }

    func onTapPatientGender(
        value: PatientGender,
    ) {
        analytics.buttonTapped(
            button: .scanPatientGender,
        )
        guard patientGender != value else {
            return
        }

        patientGender = value
    }

    func onTapPatientDateOfBirth() {
        analytics.buttonTapped(
            button: .scanPatientDateOfBirth,
        )
        coordinator.sheet(
            sheet: .selectDateOfBirth,
            arguments: SelectDateOfBirthArguments(
                currentValue: patientDateOfBirth,
                onSelected: { [weak self] date in
                    guard let self else {
                        return
                    }
                    guard patientDateOfBirth != date else {
                        return
                    }

                    animate {
                        self.patientDateOfBirth = date
                    }
                },
            ),
        )
    }

    func onSubmit() {
        analytics.buttonTapped(
            button: .scanSubmit,
        )
        switch focus {
        case .examinationNumber:
            focus = .patientName
        case .patientName:
            focus = .patientHeightCM
        case .patientHeightCM:
            focus = .patientWeightKG
        case .patientWeightKG:
            focus = .patientComplaints
        case .patientComplaints:
            focus = .examinationDescription
        case .examinationDescription, .none:
            focus = nil
        }
    }

    func togglePatientPreparedForExamination() {
        isPatientPreparedForExamination.toggle()
    }

    func onTapSelectedTemplate() {
        analytics.buttonTapped(
            button: .scanSelectedTemplate,
            parameters: AnalyticsParameters(
                values: [
                    .hasCurrentValue: .bool(
                        getSelectedTemplate() != nil,
                    ),
                ],
            ),
        )
        let ultrasoundExaminationId = ultrasoundExaminationType.id
        performLocalOperation {
            let templates = try await self.container.templateRepository.getTemplates(
                ultrasoundExaminationTypesById: self.container.ultrasoundExaminationTypesById,
            )
            return templates.filter {
                $0.ultrasoundExaminationType.id == ultrasoundExaminationId
            }
        } onSuccess: { [self] templates in
            guard !templates.isEmpty else {
                return coordinator.screen(
                    screen: .templateAdd,
                    arguments: TemplateAddArguments(
                        onAddSuccess: { [weak self] template in
                            try await self?.onTemplateSelected(
                                template,
                            )
                        },
                    ),
                )
            }

            coordinator.sheet(
                sheet: .selectTemplate,
                arguments: SelectTemplateArguments(
                    templates: templates,
                    currentValue: getSelectedTemplate(),
                    onSelected: { [weak self] template in
                        try await self?.onTemplateSelected(
                            template,
                        )
                    },
                ),
            )
        } onFailure: { _ in
            self.messager.showUnknownError(
                l10n: self.l10n,
            )
        }
    }

    func onTapResetTemplate() {
        analytics.buttonTapped(
            button: .scanResetTemplate,
        )
        performLocalOperation {
            try await self.onTemplateReset()
        } onSuccess: { _ in } onFailure: { _ in
            self.messager.showUnknownError(
                l10n: self.l10n,
            )
        }
    }

    func onTapNeuralModelSelection() {
        analytics.buttonTapped(
            button: .scanNeuralModelSelection,
            parameters: AnalyticsParameters(
                values: [
                    .modelId: .string(
                        getNeuralModel().id,
                    ),
                ],
            ),
        )
        coordinator.sheet(
            sheet: .selectNeuralModel,
            arguments: SelectNeuralModelArguments(
                currentValue: getNeuralModel(),
                onSelected: { [weak self] model in
                    try await self?.onNeuralModelSelected(
                        model,
                    )
                },
            ),
        )
    }

    func onTapSettingsAI() {
        analytics.buttonTapped(
            button: .scanSettingsAI,
        )
        coordinator.screen(
            screen: .settingsAI,
        )
    }

    func onTapClear() {
        switch state {
        case _ as ScanGenerationLoadingState: return
        default: break
        }
        analytics.buttonTapped(
            button: .scanClear,
        )
        let previous = state
        stopDraftRestoration()

        unfocus()
        performLocalOperation {
            try await self.clearDraftAndReset()
        } onSuccess: { _ in
            self.emit(
                newState: ScanInitialState(),
            )
        } onFailure: { _ in
            self.emit(
                newState: previous,
            )
            self.messager.showUnknownError(
                l10n: self.l10n,
            )
        }
    }

    func onTapFillDevelopment() {
        switch state {
        case _ as ScanGenerationLoadingState: return
        default: break
        }
        analytics.buttonTapped(
            button: .scanFill,
        )
        guard let examinationType = container.getUltrasoundExaminationTypeById(
            id: container.mockFactory.examinationTypeId,
        ) else {
            messager.showUnknownError(
                l10n: l10n,
            )
            return
        }
        performLocalOperation {
            try await self.container.ultrasoundReportRepository.setSelectedExaminationTypeId(
                id: examinationType.id,
            )
        } onSuccess: { _ in
            self.ultrasoundExaminationType = examinationType
            self.patientComplaintsTextController.setText(
                proposedValue: self.container.mockFactory.fillPatientComplaints(
                    l10n: self.l10n,
                ),
            )
            self.examinationDescriptionTextController.setText(
                proposedValue: self.container.mockFactory.fillExaminationDescription(
                    l10n: self.l10n,
                ),
            )
        } onFailure: { _ in
            self.messager.showUnknownError(
                l10n: self.l10n,
            )
        }
    }

    func onTapSpeech() {
        analytics.buttonTapped(
            button: .scanSpeech,
        )
        coordinator.run(
            feature: .formCompletionViaMicrophone,
        ) {
            self.startSpeechFlow()
        }
    }

    func onTapScan() {
        guard operationTask == nil else {
            return
        }
        switch state {
        case _ as ScanGenerationLoadingState: return
        default: break
        }
        analytics.buttonTapped(
            button: .scanGenerate,
            parameters: AnalyticsParameters(
                values: [.itemCount: .int(
                    photos.count,
                ), .modelId: .string(
                    getNeuralModel().id,
                )],
            ),
        )
        if let invalidFocus = firstInvalidFocus() {
            focus = invalidFocus
            return
        }
        if draftRestorationTask != nil || !draftRestorationCancellables.isEmpty {
            stopDraftRestoration()
            startDraftObservation()
            saveCurrentDraft(
                isPhotosChanged: true,
            )
        }
        unfocus()
        performLocalOperation {
            try await self.container.userSettingsRepository.getIsNeedPatientConsent()
        } onSuccess: { isNeedPatientConsent in
            if isNeedPatientConsent {
                self.coordinator.sheet(
                    sheet: .patientConsent,
                    arguments: PatientConsentArguments(
                        onConfirm: { [weak self] in
                            self?.prepareReportGeneration()
                        },
                    ),
                )
            } else {
                self.prepareReportGeneration()
            }
        } onFailure: { _ in
            self.messager.showUnknownError(
                l10n: self.l10n,
            )
        }
    }

    func loadDraft() async throws -> UltrasoundExaminationDraft? {
        try await container.ultrasoundDraftRepository.getDraft()
    }

    func applyDraft(
        draft: UltrasoundExaminationDraft,
    ) {
        let draftForm = draft.form
        photos = Array(
            draft.photos.prefix(
                photoMaxCount,
            ),
        )
        examinationNumberTextController.restoreText(
            storedValue: draftForm.examinationNumber,
        )
        patientNameTextController.restoreText(
            storedValue: draftForm.patientName,
        )
        patientGender = draftForm.patientGender
        patientDateOfBirth = draftForm.patientDateOfBirth
        patientHeightCMTextController.restoreText(
            storedValue: draftForm.patientHeightCM,
        )
        patientWeightKGTextController.restoreText(
            storedValue: draftForm.patientWeightKG,
        )
        patientComplaintsTextController.restoreText(
            storedValue: draftForm.patientComplaints,
        )
        examinationDescriptionTextController.restoreText(
            storedValue: draftForm.examinationDescription,
        )
        isPatientPreparedForExamination = draftForm.isPatientPreparedForExamination
    }

    func clearDraft() async throws {
        try await container.ultrasoundDraftRepository.clearDraft(
            generation: draftGeneration,
        )
    }

    func makeDraftSnapshot() -> UltrasoundExaminationDraftForm {
        UltrasoundExaminationDraftForm(
            examinationNumber: examinationNumberTextController.text,
            patientName: patientNameTextController.text,
            patientGender: patientGender,
            patientDateOfBirth: patientDateOfBirth,
            patientHeightCM: patientHeightCMTextController.text,
            patientWeightKG: patientWeightKGTextController.text,
            patientComplaints: patientComplaintsTextController.text,
            examinationDescription: examinationDescriptionTextController.text,
            isPatientPreparedForExamination: isPatientPreparedForExamination,
        )
    }

    func saveDraftSnapshot(
        draft: UltrasoundExaminationDraftForm,
    ) async throws {
        try await container.ultrasoundDraftRepository.saveForm(
            generation: draftGeneration,
            form: draft,
        )
    }

    func onDraftSaveFailed(
        error _: Error,
    ) {
        messager.show(
            type: .error,
            title: l10n[
                .scanDraftSaveErrorMessageTitle,
            ],
            description: l10n[
                .scanDraftSaveErrorMessageDescription,
            ],
        )
    }

    func draftChangePublishers() -> [AnyPublisher<Void, Never>] {
        [
            examinationNumberTextController.$text
                .dropFirst()
                .map { _ in
                    ()
                }
                .eraseToAnyPublisher(),
            patientNameTextController.$text
                .dropFirst()
                .map { _ in
                    ()
                }
                .eraseToAnyPublisher(),
            $patientGender
                .dropFirst()
                .map { _ in
                    ()
                }
                .eraseToAnyPublisher(),
            $patientDateOfBirth
                .dropFirst()
                .map { _ in
                    ()
                }
                .eraseToAnyPublisher(),
            patientHeightCMTextController.$text
                .dropFirst()
                .map { _ in
                    ()
                }
                .eraseToAnyPublisher(),
            patientWeightKGTextController.$text
                .dropFirst()
                .map { _ in
                    ()
                }
                .eraseToAnyPublisher(),
            patientComplaintsTextController.$text
                .dropFirst()
                .map { _ in
                    ()
                }
                .eraseToAnyPublisher(),
            examinationDescriptionTextController.$text
                .dropFirst()
                .map { _ in
                    ()
                }
                .eraseToAnyPublisher(),
            $isPatientPreparedForExamination
                .dropFirst()
                .map { _ in
                    ()
                }
                .eraseToAnyPublisher(),
        ]
    }

    private func loadInitialDraft() {
        guard draftRestorationTask == nil else {
            return
        }
        trackDraftRestorationChanges()
        emit(
            newState: ScanInitialState(),
        )
        draftRestorationTask = Task { [weak self] in
            guard let self else {
                return
            }
            do {
                let typeID = try await container.ultrasoundReportRepository.getSelectedExaminationTypeId()
                let draft = try await loadDraft()
                let result: DraftInitializationResult = if let draft {
                    .draft(
                        draft,
                    )
                } else {
                    await .defaults(
                        reportsCount: try? container.ultrasoundReportRepository.getReportsCount(),
                    )
                }
                guard !Task.isCancelled else {
                    return
                }
                draftRestorationCancellables.removeAll()
                applyInitialDraft(
                    result: result,
                    typeID: typeID,
                )
                let isEdited = !draftRestorationChangedFields.isEmpty
                let isPhotosChanged = draftRestorationChangedFields.contains(
                    \.photos,
                )
                draftRestorationChangedFields.removeAll()
                draftRestorationTask = nil
                startDraftObservation()
                if isEdited {
                    saveCurrentDraft(
                        isPhotosChanged: isPhotosChanged,
                    )
                }
            } catch {
                guard !Task.isCancelled else {
                    return
                }
                draftRestorationTask = nil

                emit(
                    newState: ScanInitializationErrorState(
                        error: error,
                    ),
                )
                messager.showUnknownError(
                    l10n: l10n,
                )
            }
        }
    }

    private func trackDraftRestorationChanges() {
        guard draftRestorationCancellables.isEmpty else {
            return
        }
        let fields: [(PartialKeyPath<ScanViewModel>, AnyPublisher<Void, Never>)] = [
            (\.examinationNumberTextController, examinationNumberTextController.$text.dropFirst().map { _ in
                ()
            }.eraseToAnyPublisher()),
            (\.patientNameTextController, patientNameTextController.$text.dropFirst().map { _ in
                ()
            }.eraseToAnyPublisher()),
            (\.patientGender, $patientGender.dropFirst().map { _ in
                ()
            }.eraseToAnyPublisher()),
            (\.patientDateOfBirth, $patientDateOfBirth.dropFirst().map { _ in
                ()
            }.eraseToAnyPublisher()),
            (\.patientHeightCMTextController, patientHeightCMTextController.$text.dropFirst().map { _ in
                ()
            }.eraseToAnyPublisher()),
            (\.patientWeightKGTextController, patientWeightKGTextController.$text.dropFirst().map { _ in
                ()
            }.eraseToAnyPublisher()),
            (\.patientComplaintsTextController, patientComplaintsTextController.$text.dropFirst().map { _ in
                ()
            }.eraseToAnyPublisher()),
            (\.examinationDescriptionTextController, examinationDescriptionTextController.$text.dropFirst().map { _ in
                ()
            }.eraseToAnyPublisher()),
            (\.isPatientPreparedForExamination, $isPatientPreparedForExamination.dropFirst().map { _ in
                ()
            }.eraseToAnyPublisher()),
            (\.photos, $photos.dropFirst().map { _ in
                ()
            }.eraseToAnyPublisher()),
            (\.ultrasoundExaminationType, $ultrasoundExaminationType.dropFirst().map { _ in
                ()
            }.eraseToAnyPublisher()),
        ]
        for (field, publisher) in fields {
            publisher.sink { [weak self] _ in
                self?.draftRestorationChangedFields.insert(
                    field,
                )
            }.store(
                in: &draftRestorationCancellables,
            )
        }
    }

    private func applyInitialDraft(
        result: DraftInitializationResult,
        typeID: String?,
    ) {
        let form: UltrasoundExaminationDraftForm?
        switch result {
        case let .draft(
            draft,
        ):
            form = draft.form
            if !draftRestorationChangedFields.contains(
                \.photos,
            ) {
                photos = Array(
                    draft.photos.prefix(
                        photoMaxCount,
                    ),
                )
            }
        case let .defaults(
            reportsCount,
        ):
            form = reportsCount.map { count in
                UltrasoundExaminationDraftForm(
                    examinationNumber: l10n.text(
                        key: .scanExaminationDefaultNumberLabel,
                        values: [.count: String(
                            count,
                        )],
                    ),
                    patientName: l10n.text(
                        key: .scanPatientDefaultNameLabel,
                        values: [.count: String(
                            count,
                        )],
                    ),
                    patientGender: .male,
                    patientDateOfBirth: defaultPatientDateOfBirth,
                    patientHeightCM: "",
                    patientWeightKG: "",
                    patientComplaints: "",
                    examinationDescription: "",
                    isPatientPreparedForExamination: true,
                )
            }
        }
        if !draftRestorationChangedFields.contains(
            \.ultrasoundExaminationType,
        ), let typeID, let type = container.ultrasoundExaminationTypesById[
            typeID,
        ] {
            ultrasoundExaminationType = type
        }
        guard let form else {
            return
        }
        let textFields: [(PartialKeyPath<ScanViewModel>, DTextFieldController, String)] = [
            (\.examinationNumberTextController, examinationNumberTextController, form.examinationNumber),
            (\.patientNameTextController, patientNameTextController, form.patientName),
            (\.patientHeightCMTextController, patientHeightCMTextController, form.patientHeightCM),
            (\.patientWeightKGTextController, patientWeightKGTextController, form.patientWeightKG),
            (\.patientComplaintsTextController, patientComplaintsTextController, form.patientComplaints),
            (\.examinationDescriptionTextController, examinationDescriptionTextController, form.examinationDescription),
        ]
        for (field, inputTextController, value) in textFields where !draftRestorationChangedFields.contains(
            field,
        ) {
            inputTextController.restoreText(
                storedValue: value,
            )
        }
        if !draftRestorationChangedFields.contains(
            \.patientGender,
        ) {
            patientGender = form.patientGender
        }
        if !draftRestorationChangedFields.contains(
            \.patientDateOfBirth,
        ) {
            patientDateOfBirth = form.patientDateOfBirth
        }
        if !draftRestorationChangedFields.contains(
            \.isPatientPreparedForExamination,
        ) {
            isPatientPreparedForExamination = form.isPatientPreparedForExamination
        }
    }

    private func stopDraftRestoration() {
        draftRestorationTask?.cancel()
        draftRestorationTask = nil
        draftRestorationCancellables.removeAll()
        draftRestorationChangedFields.removeAll()
    }

    private func saveCurrentDraft(
        isPhotosChanged: Bool,
    ) {
        let form = makeDraftSnapshot()
        let currentPhotos = photos
        draftAutosaver.enqueue { [weak self] in
            guard let self else {
                return
            }
            try await saveDraftSnapshot(
                draft: form,
            )
            if isPhotosChanged {
                try await container.ultrasoundDraftRepository.savePhotos(
                    generation: draftGeneration,
                    photos: currentPhotos,
                    currentForm: form,
                )
            }
        }
    }

    private func startDraftObservation() {
        startDraftAutosave()

        draftPhotosCancellable = $photos
            .dropFirst()
            .removeDuplicates()
            .sink { [weak self] receivedPhotos in
                guard let self else {
                    return
                }

                saveDraftPhotos(
                    draftPhotos: receivedPhotos,
                )
            }

        startDraftLifecycleObservation()
    }

    private func startDraftLifecycleObservation() {
        guard draftLifecycleCancellable == nil else {
            return
        }
        draftLifecycleCancellable = NotificationCenter.default
            .publisher(
                for: UIApplication.willResignActiveNotification,
            )
            .sink { [weak self] _ in
                self?.onBackground()
            }
    }

    private func stopDraftObservation() {
        stopDraftAutosave()
        draftPhotosCancellable?.cancel()
        draftPhotosCancellable = nil
    }

    private func saveDraftPhotos(
        draftPhotos: [UltrasoundExaminationScanPhoto],
    ) {
        let currentForm = makeDraftSnapshot()
        draftAutosaver.enqueue { [weak self] in
            guard let self else {
                return
            }

            try await container.ultrasoundDraftRepository.savePhotos(
                generation: draftGeneration,
                photos: draftPhotos,
                currentForm: currentForm,
            )
        }
    }

    private func onTapCamera() {
        switch (state, isPhotoLimitReached) {
        case (_ as ScanGenerationLoadingState, _), (_, true): return
        default: break
        }

        analytics.buttonTapped(
            button: .scanCamera,
        )
        unfocus()
        performLocalOperation {
            await self.container.permissionManager.isGranted(
                type: .camera,
            )
        } onSuccess: { [self] isGranted in
            guard isGranted else {
                return coordinator.sheet(
                    sheet: .permissionCamera,
                )
            }

            let cameraController = cameraController ?? DCameraControllerFactory.make()
            self.cameraController = cameraController
            coordinator.sheet(
                sheet: .scanCamera,
                arguments: ScanCameraArguments(
                    cameraController: cameraController,
                    getPhotos: { [weak self] in
                        self?.photos ?? []
                    },
                    onPhotosUpdated: { [weak self] updatedPhotos in
                        self?.photos = updatedPhotos
                    },
                    photoMaxCount: photoMaxCount,
                ),
            )
        } onFailure: { _ in
            self.messager.showUnknownError(
                l10n: self.l10n,
            )
        }
    }

    private func onTapGallery() {
        switch (state, isPhotoLimitReached) {
        case (_ as ScanGenerationLoadingState, _), (_, true): return
        default: break
        }

        analytics.buttonTapped(
            button: .scanGallery,
            parameters: AnalyticsParameters(
                values: [
                    .selectionLimit: .int(
                        gallerySelectionLimit,
                    ),
                ],
            ),
        )
        performLocalOperation {
            await self.container.permissionManager.isGranted(
                type: .photoLibrary,
            )
        } onSuccess: { [self] isGranted in
            guard isGranted else {
                return coordinator.sheet(
                    sheet: .permissionPhotoLibrary,
                )
            }

            coordinator.sheet(
                sheet: .photoLibraryPicker,
                arguments: PhotoLibraryPickerArguments(
                    selectionLimit: gallerySelectionLimit,
                    onComplete: { [weak self] images in
                        guard let self else {
                            return
                        }

                        onSelectGalleryImages(
                            images: images,
                        )
                    },
                ),
            )
        } onFailure: { _ in
            self.messager.showUnknownError(
                l10n: self.l10n,
            )
        }
    }

    private func onSelectGalleryImages(
        images: [UIImage],
    ) {
        guard photos.count < photoMaxCount else {
            return
        }

        let availableCount = photoMaxCount - photos.count
        Task {
            var newPhotos: [UltrasoundExaminationScanPhoto] = []
            for image in images.prefix(
                availableCount,
            ) {
                await newPhotos.append(
                    UltrasoundExaminationScanPhoto.make(
                        image: image,
                    ),
                )
            }

            guard !Task.isCancelled else {
                return
            }
            animate {
                self.photos.append(
                    contentsOf: newPhotos.prefix(
                        max(
                            photoMaxCount - photos.count,
                            0,
                        ),
                    ),
                )
            }
        }
    }

    private func startSpeechFlow() {
        performLocalOperation {
            await self.container.permissionManager.isGranted(
                type: .microphone,
            )
        } onSuccess: { [self] isGranted in
            if !isGranted {
                return coordinator.sheet(
                    sheet: .permissionSpeech,
                )
            }

            let examinationType = ultrasoundExaminationType
            coordinator.sheet(
                sheet: .scanSpeech,
                arguments: ScanSpeechArguments(
                    examinationType: examinationType,
                    onConfirm: { [weak self] proposals in
                        guard let self, ultrasoundExaminationType.id == examinationType.id,
                              let updatedForm = ScanFormPatch.apply(
                                  proposals: proposals,
                                  to: makeDraftSnapshot(),
                              )
                        else {
                            return false
                        }
                        applyDraft(
                            draft: UltrasoundExaminationDraft(
                                form: updatedForm,
                                photos: photos,
                            ),
                        )
                        return true
                    },
                ),
            )
        } onFailure: { _ in
            self.messager.showUnknownError(
                l10n: self.l10n,
            )
        }
    }

    private func prepareReportGeneration() {
        guard operationTask == nil else {
            return
        }
        switch state {
        case _ as ScanGenerationLoadingState: return
        default: break
        }
        operationTask = Task { [weak self] in
            guard let self else {
                return
            }
            defer {
                if !Task.isCancelled {
                    operationTask = nil
                }
            }
            do {
                try Task.checkCancellation()
                switch try await coordinator.prepareReportGeneration() {
                case .proceed: try await performScan()
                case .routed: break
                }
            } catch {
                guard !Task.isCancelled else {
                    return
                }
                switch state {
                case _ as ScanGenerationLoadingState:
                    onGenerationFailed(
                        error: error,
                    )
                default:
                    messager.showUnknownError(
                        l10n: l10n,
                    )
                }
            }
        }
        lastTask = operationTask
    }

    private func performScan() async throws {
        guard let number = examinationNumberTextController.value,
              let patientName = patientNameTextController.value,
              let description = examinationDescriptionTextController.value
        else {
            return
        }
        let snapshot = makeDraftSnapshot()
        let examinationData = UltrasoundExaminationData(
            ultrasoundExaminationTypeId: ultrasoundExaminationType.id,
            photos: photos,
            examinationNumber: number,
            patientName: patientName,
            patientGender: patientGender,
            patientDateOfBirth: patientDateOfBirth,
            patientHeight: patientHeightCMTextController.value.flatMap(
                Double.init,
            ),
            patientWeight: patientWeightKGTextController.value.flatMap(
                Double.init,
            ),
            patientComplaints: patientComplaintsTextController.value,
            examinationDescription: description,
            isPatientPreparedForExamination: isPatientPreparedForExamination,
            isPatientConsent: true,
        )
        let settings = settingsAI
        let template = getSelectedTemplate()?.content
        emit(
            newState: ScanGenerationLoadingState(
                snapshot: snapshot,
            ),
        )
        let request = try await UltrasoundExaminationRequest(
            settingsAI: settings,
            examinationData: examinationData,
            template: template,
            isRecommendationsIncluded: container.userSettingsRepository.getIsRecommendationsIncluded(),
            isPhotoRemarks: container.userSettingsRepository.getIsPhotoRemarks(),
            isDescriptionRemarks: container.userSettingsRepository.getIsDescriptionRemarks(),
        )
        try Task.checkCancellation()
        let report = try await onStartReportGeneration(
            request,
        )
        try Task.checkCancellation()
        try await finishScan(
            report: report,
            snapshot: snapshot,
        )
    }

    private func finishScan(
        report: UltrasoundExaminationReport,
        snapshot: UltrasoundExaminationDraftForm,
    ) async throws {
        if snapshot == makeDraftSnapshot(), report.examinationData.photos.map(
            \.id,
        ) == photos.map(
            \.id,
        ) {
            do {
                try await clearDraftAndReset()
            } catch is CancellationError {
                throw CancellationError()
            } catch {
                onDraftSaveFailed(
                    error: error,
                )
            }
        }
        try Task.checkCancellation()
        emit(
            newState: ScanInitialState(),
        )
        coordinator.sheet(
            sheet: .reportReceived,
            arguments: ReportReceivedArguments(
                report: report,
            ),
        )
    }

    private func onGenerationFailed(
        error: Error,
    ) {
        emit(
            newState: ScanErrorState(
                error: error,
            ),
        )
        messager.showUnknownError(
            l10n: l10n,
        )
    }

    private func clearDraftAndReset() async throws {
        stopDraftObservation()
        trackDraftRestorationChanges()
        defer {
            let isEdited = !draftRestorationChangedFields.isEmpty
            draftRestorationCancellables.removeAll()
            draftRestorationChangedFields.removeAll()
            startDraftObservation()
            if isEdited {
                saveCurrentDraft(
                    isPhotosChanged: true,
                )
            }
        }
        try await waitForPendingDraftSave()
        try await clearDraft()
        let reportsCount = try await container.ultrasoundReportRepository.getReportsCount()
        try Task.checkCancellation()
        draftRestorationCancellables.removeAll()
        applyInitialDraft(
            result: .defaults(
                reportsCount: reportsCount,
            ),
            typeID: nil,
        )
        if !draftRestorationChangedFields.contains(
            \.photos,
        ) {
            photos.removeAll()
        }
    }

    private func clearForm() {
        photos.removeAll()
        examinationNumberTextController.clear()
        patientNameTextController.clear()
        patientGender = .male
        patientDateOfBirth = defaultPatientDateOfBirth
        patientHeightCMTextController.clear()
        patientWeightKGTextController.clear()
        patientComplaintsTextController.clear()
        examinationDescriptionTextController.clear()
        isPatientPreparedForExamination = true
    }

    private func startExaminationObservation() {
        guard examinationObservation == nil else {
            return
        }
        neuralModel = getNeuralModel()
        template = getSelectedTemplate()
        examinationObservation = observeExaminationChanges { [weak self] in
            guard let self else {
                return
            }
            neuralModel = getNeuralModel()
            template = getSelectedTemplate()
        }
    }
}
