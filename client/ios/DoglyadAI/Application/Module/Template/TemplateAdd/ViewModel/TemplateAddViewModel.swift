import Combine
import DoglyadAIUI
import Foundation
import NestedObservableObject
import Router
import SwiftUI

@MainActor
final class TemplateAddViewModel: DModuleViewModel<any TemplateAddStateProtocol>, DTextFieldFocusValidatingProtocol {
    @Published var focus: TemplateAddFocus?
    @Published var ultrasoundExaminationType: UltrasoundExaminationType
    @NestedObservableObject var nameTextController: DTextFieldController
    @NestedObservableObject var templateTextController: DTextFieldController
    private let templateId = UUID()
    private let messager: DMessager
    private let onSaveTemplate: (UltrasoundExaminationTemplate) async throws -> Void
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
        onSaveTemplate: @escaping (UltrasoundExaminationTemplate) async throws -> Void,
    ) {
        ultrasoundExaminationType = container.ultrasoundExaminationTypeDefault

        _nameTextController = NestedObservableObject(
            wrappedValue: DTextFieldController(
                isRequired: true,
                formatters: [
                    DTextFieldMaxLengthFormatter(
                        maxLength: container.applicationConfig.templateAdd.nameMaxLength,
                    ),
                ],
                validators: [
                    DTextFieldLengthValidator(
                        validRange: 0 ... container.applicationConfig.templateAdd.nameMaxLength,
                        invalidValueErrorText: container.l10n.text(
                            key: .errorFieldLengthExceededDescription,
                            values: [.maxLength: String(
                                container.applicationConfig.templateAdd.nameMaxLength,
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
                        maxLength: container.applicationConfig.templateAdd.contentMaxLength,
                    ),
                ],
                validators: [
                    DTextFieldLengthValidator(
                        validRange: 0 ... container.applicationConfig.templateAdd.contentMaxLength,
                        invalidValueErrorText: container.l10n.text(
                            key: .errorFieldLengthExceededDescription,
                            values: [.maxLength: String(
                                container.applicationConfig.templateAdd.contentMaxLength,
                            )],
                        ),
                    ),
                ],
            ),
        )
        self.messager = messager
        self.onSaveTemplate = onSaveTemplate

        super.init(
            state: TemplateAddInitialState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .screen(
                .templateAdd,
            ),
        )
        _ = nameTextController
        _ = templateTextController
    }

    var focusList: [DTextFieldFocusValidationItem<TemplateAddFocus>] {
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
        let initialTypeID = ultrasoundExaminationType.id
        initializationTask = handle {
            try await self.container.ultrasoundReportRepository.getSelectedExaminationTypeId()
        } onMainSuccess: { id in
            guard !Task.isCancelled, self.initializationReadID == readID else {
                return
            }
            self.initializationReadID = nil
            if self.ultrasoundExaminationType.id == initialTypeID, let id, let type = self.container.ultrasoundExaminationTypesById[
                id,
            ] {
                self.ultrasoundExaminationType = type
            }
        } onMainUnknownError: { _ in
            guard !Task.isCancelled, self.initializationReadID == readID else {
                return
            }
            self.initializationReadID = nil
        }
    }

    override func onDisappear() {
        super.onDisappear()
        initializationTask?.cancel()
        initializationReadID = nil
    }

    func onTapBack() {
        analytics.buttonTapped(
            button: .templateAddBack,
        )
        cancelOperationTask()
        initializationTask?.cancel()
        initializationReadID = nil
        coordinator.pop()
    }

    func onFocusChanged(
        newFocus: TemplateAddFocus?,
    ) {
        focus = newFocus
    }

    func unfocus() {
        focus = nil
    }

    func onSubmit() {
        analytics.buttonTapped(
            button: .templateAddSubmit,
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
        initializationTask?.cancel()
        initializationReadID = nil
        analytics.buttonTapped(
            button: .templateAddExaminationType,
        )
        coordinator.sheet(
            sheet: .selectUltrasoundExaminationType,
            arguments: SelectUltrasoundExaminationTypeArguments(
                currentValue: ultrasoundExaminationType,
                onSelected: { [weak self] type in
                    self?.animate {
                        self?.ultrasoundExaminationType = type
                    }
                },
            ),
        )
    }

    func onTapReadyMadeTemplates() {
        analytics.buttonTapped(
            button: .templateAddReadyMadeTemplates,
        )
        unfocus()
        coordinator.screen(
            screen: .readyMadeTemplateList,
            arguments: ReadyMadeTemplateListArguments(
                onTemplateSelected: { [weak self] template in
                    self?.onReadyMadeTemplateSelected(
                        template: template,
                    )
                },
            ),
        )
    }

    func onTapSave() {
        initializationTask?.cancel()
        initializationReadID = nil
        analytics.buttonTapped(
            button: .templateAddSave,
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
            id: templateId,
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
                newState: TemplateAddErrorState(
                    error: error,
                ),
            )

            self.messager.showUnknownError(
                l10n: self.container.l10n,
            )
        }
    }

    private func onReadyMadeTemplateSelected(
        template: UltrasoundExaminationReadyMadeTemplate,
    ) {
        initializationTask?.cancel()
        initializationReadID = nil
        guard let examinationType = container.getUltrasoundExaminationTypeById(
            id: template.examinationType,
        ) else {
            return
        }

        ultrasoundExaminationType = examinationType
        nameTextController.restoreText(
            storedValue: String(
                localized: template.localizedTitle,
            ),
        )
        templateTextController.restoreText(
            storedValue: template.content,
        )
    }
}
