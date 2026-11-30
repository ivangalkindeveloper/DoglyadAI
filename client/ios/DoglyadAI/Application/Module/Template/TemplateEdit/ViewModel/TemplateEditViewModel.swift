import Combine
import DoglyadAINetwork
import DoglyadAIUI
import Foundation
import Handler
import NestedObservableObject
import Router
import SwiftUI

@MainActor
final class TemplateEditViewModel: DModuleViewModel<any TemplateEditStateProtocol>, DTextFieldFocusValidatingProtocol {
    @Published var focus: TemplateEditFocus?
    @Published var ultrasoundExaminationType: UltrasoundExaminationType
    @NestedObservableObject var nameTextController: DTextFieldController
    @NestedObservableObject var templateTextController: DTextFieldController
    private var isNameEdited = false
    private var isContentEdited = false
    private var isExaminationTypeEdited = false
    private var isTemplateRestored = false
    private var nameObservation: AnyCancellable?
    private var contentObservation: AnyCancellable?
    private let messager: DMessager
    private let arguments: TemplateEditArguments
    private let onSaveTemplate: (UltrasoundExaminationTemplate) async throws -> Void
    private let onDeleteTemplate: (UUID) async throws -> Void
    private var initializationTask: Task<Void, Never>?
    private var initializationReadID: UUID?

    init(
        container: DependencyContainer,
        router: DRouter,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
        messager: DMessager,
        arguments: TemplateEditArguments,
        onSaveTemplate: @escaping (UltrasoundExaminationTemplate) async throws -> Void,
        onDeleteTemplate: @escaping (UUID) async throws -> Void,
    ) {
        ultrasoundExaminationType = container.ultrasoundExaminationTypeDefault

        _nameTextController = NestedObservableObject(
            wrappedValue: DTextFieldController(
                isRequired: true,
                formatters: [
                    DTextFieldMaxLengthFormatter(
                        maxLength: container.applicationConfig.templateEdit.nameMaxLength,
                    ),
                ],
                validators: [
                    DTextFieldLengthValidator(
                        validRange: 0 ... container.applicationConfig.templateEdit.nameMaxLength,
                        invalidValueErrorText: container.l10n.text(
                            key: .errorFieldLengthExceededDescription,
                            values: [.maxLength: String(
                                container.applicationConfig.templateEdit.nameMaxLength,
                            )],
                        ),
                    ),
                ],
            ),
        )
        _templateTextController = NestedObservableObject(
            wrappedValue: DTextFieldController(
                isRequired: true,
                formatters: [
                    DTextFieldMaxLengthFormatter(
                        maxLength: container.applicationConfig.templateEdit.contentMaxLength,
                    ),
                ],
                validators: [
                    DTextFieldLengthValidator(
                        validRange: 0 ... container.applicationConfig.templateEdit.contentMaxLength,
                        invalidValueErrorText: container.l10n.text(
                            key: .errorFieldLengthExceededDescription,
                            values: [.maxLength: String(
                                container.applicationConfig.templateEdit.contentMaxLength,
                            )],
                        ),
                    ),
                ],
            ),
        )
        self.messager = messager
        self.arguments = arguments
        self.onSaveTemplate = onSaveTemplate
        self.onDeleteTemplate = onDeleteTemplate

        super.init(
            state: TemplateEditInitialState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .screen(
                .templateEdit,
            ),
        )
        _ = nameTextController
        _ = templateTextController
    }

    var focusList: [DTextFieldFocusValidationItem<TemplateEditFocus>] {
        [
            DTextFieldFocusValidationItem(
                focus: .name,
                inputTextController: nameTextController,
            ),
            DTextFieldFocusValidationItem(
                focus: .content,
                inputTextController: templateTextController,
            ),
        ]
    }

    var isPreviousFieldFocusable: Bool {
        switch focus {
        case .name, .none:
            false
        case .content:
            true
        }
    }

    var isNextFieldFocusable: Bool {
        switch focus {
        case .name:
            true
        case .content, .none:
            false
        }
    }

    override func onInit() {
        initializationTask?.cancel()
        let readID = UUID()
        initializationReadID = readID
        if nameObservation == nil {
            nameObservation = nameTextController.$text.dropFirst().sink { [weak self] _ in
                self?.isNameEdited = true
            }
        }
        if contentObservation == nil {
            contentObservation = templateTextController.$text.dropFirst().sink { [weak self] _ in
                self?.isContentEdited = true
            }
        }

        initializationTask = handle {
            try await self.container.templateRepository.getTemplate(
                id: self.arguments.templateId,
                ultrasoundExaminationTypesById: self.container.ultrasoundExaminationTypesById,
            )
        } onMainSuccess: { template in
            guard !Task.isCancelled, self.initializationReadID == readID else {
                return
            }
            self.initializationReadID = nil
            guard let template else {
                self.emit(
                    newState: TemplateEditInitializationErrorState(
                        error: CocoaError(
                            .fileReadNoSuchFile,
                        ),
                    ),
                )
                self.messager.showUnknownError(
                    l10n: self.container.l10n,
                )
                return
            }
            self.cancelInputObservations()
            if !self.isExaminationTypeEdited {
                self.ultrasoundExaminationType = self.container.ultrasoundExaminationTypesById[
                    template.ultrasoundExaminationType.id,
                ] ?? self.container.ultrasoundExaminationTypeDefault
            }
            if !self.isNameEdited {
                self.nameTextController.restoreText(
                    storedValue: template.name,
                )
            }
            if !self.isContentEdited {
                self.templateTextController.restoreText(
                    storedValue: template.content,
                )
            }
            self.isTemplateRestored = true
            self.emit(
                newState: TemplateEditInitialState(),
            )
        } onMainUnknownError: { error in
            guard !Task.isCancelled, self.initializationReadID == readID else {
                return
            }
            self.initializationReadID = nil
            self.emit(
                newState: TemplateEditInitializationErrorState(
                    error: error,
                ),
            )

            self.messager.showUnknownError(
                l10n: self.container.l10n,
            )
        }
    }

    override func onReappear() {
        if !isTemplateRestored {
            onInit()
        }
    }

    override func onDisappear() {
        super.onDisappear()
        cancelInputObservations()
        initializationTask?.cancel()
        initializationReadID = nil
    }

    func onTapRetryInitialization() {
        onInit()
    }

    func onTapBack() {
        analytics.buttonTapped(
            button: .templateEditBack,
        )
        cancelOperationTask()
        initializationTask?.cancel()
        initializationReadID = nil
        cancelInputObservations()
        coordinator.pop()
    }

    func onFocusChanged(
        newFocus: TemplateEditFocus?,
    ) {
        focus = newFocus
    }

    func unfocus() {
        focus = nil
    }

    func onSubmit() {
        analytics.buttonTapped(
            button: .templateEditSubmit,
        )
        switch focus {
        case .name:
            focus = .content
        case .content, .none:
            focus = nil
        }
    }

    func onTapToolbarUp() {
        switch focus {
        case .name, .none:
            break
        case .content:
            focus = .name
        }
    }

    func onTapToolbarDown() {
        switch focus {
        case .name:
            focus = .content
        case .content, .none:
            break
        }
    }

    func onTapExaminationType() {
        analytics.buttonTapped(
            button: .templateEditExaminationType,
        )
        coordinator.sheet(
            sheet: .selectUltrasoundExaminationType,
            arguments: SelectUltrasoundExaminationTypeArguments(
                currentValue: ultrasoundExaminationType,
                onSelected: { [weak self] type in
                    self?.animate {
                        self?.isExaminationTypeEdited = true
                        self?.ultrasoundExaminationType = type
                    }
                },
            ),
        )
    }

    func onTapSave() {
        guard initializationReadID == nil else {
            return
        }
        switch state {
        case _ as TemplateEditInitializationErrorState: return;
        default: break
        }
        analytics.buttonTapped(
            button: .templateEditSave,
        )
        if let invalidFocus = firstInvalidFocus() {
            focus = invalidFocus
            return
        }

        guard let name = nameTextController.value,
              let content = templateTextController.value
        else {
            return
        }

        unfocus()

        let template = UltrasoundExaminationTemplate(
            id: arguments.templateId,
            ultrasoundExaminationType: ultrasoundExaminationType,
            name: name,
            content: content,
        )

        performLocalOperation {
            try await self.onSaveTemplate(
                template,
            )
        } onSuccess: { _ in
            self.messager.show(
                type: .success,
                title: self.container.l10n[
                    .templateSavedSuccessTitle,
                ],
                description: self.container.l10n[
                    .templateSavedSuccessDescription,
                ],
            )
            if self.nameTextController.value == template.name,
               self.templateTextController.value == template.content,
               self.ultrasoundExaminationType == template.ultrasoundExaminationType
            {
                self.coordinator.pop()
            }
        } onFailure: { error in
            self.emit(
                newState: TemplateEditErrorState(
                    error: error,
                ),
            )

            self.messager.showUnknownError(
                l10n: self.container.l10n,
            )
        }
    }

    func onTapDelete() {
        switch state {
        case _ as TemplateEditInitializationErrorState: return
        default: break
        }

        analytics.buttonTapped(
            button: .templateEditDelete,
        )
        coordinator.sheet(
            sheet: .templateDelete,
            arguments: TemplateDeleteArguments(
                onConfirm: { [weak self] in
                    self?.deleteTemplate()
                },
            ),
        )
    }

    private func deleteTemplate() {
        switch state {
        case _ as TemplateEditInitializationErrorState: return
        default: break
        }

        unfocus()

        performLocalOperation {
            try await self.onDeleteTemplate(
                self.arguments.templateId,
            )
        } onSuccess: { _ in
            self.messager.show(
                type: .success,
                title: self.container.l10n[
                    .templateDeletedSuccessTitle,
                ],
                description: self.container.l10n[
                    .templateDeletedSuccessDescription,
                ],
            )
            self.coordinator.pop()
        } onFailure: { error in
            self.emit(
                newState: TemplateEditErrorState(
                    error: error,
                ),
            )

            self.messager.showUnknownError(
                l10n: self.container.l10n,
            )
        }
    }

    private func cancelInputObservations() {
        nameObservation?.cancel()
        nameObservation = nil
        contentObservation?.cancel()
        contentObservation = nil
    }
}
