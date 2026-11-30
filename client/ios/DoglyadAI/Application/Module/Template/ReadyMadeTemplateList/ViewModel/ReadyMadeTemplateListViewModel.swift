import Combine
import DoglyadAIUI
import Foundation
import Handler
import NestedObservableObject
import Router
import SwiftUI

@MainActor
final class ReadyMadeTemplateListViewModel: DModuleViewModel<any ReadyMadeTemplateListStateProtocol> {
    private let messager: DMessager
    @Published var focus: ReadyMadeTemplateListFocus?
    @NestedObservableObject var searchTextController: DTextFieldController
    private let arguments: ReadyMadeTemplateListArguments

    init(
        messager: DMessager,
        container: DependencyContainer,
        router: DRouter,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
        arguments: ReadyMadeTemplateListArguments,
    ) {
        self.messager = messager

        _searchTextController = NestedObservableObject(
            wrappedValue: DTextFieldController(
                formatters: [
                    DTextFieldMaxLengthFormatter(
                        maxLength: container.applicationConfig.readyMadeTemplateList.searchMaxLength,
                    ),
                ],
                validators: [
                    DTextFieldLengthValidator(
                        validRange: 0 ... container.applicationConfig.readyMadeTemplateList.searchMaxLength,
                        invalidValueErrorText: container.l10n.text(
                            key: .errorFieldLengthExceededDescription,
                            values: [.maxLength: String(
                                container.applicationConfig.readyMadeTemplateList.searchMaxLength,
                            )],
                        ),
                    ),
                ],
            ),
        )
        self.arguments = arguments

        super.init(
            state: ReadyMadeTemplateListLoadingState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .screen(
                .readyMadeTemplateList,
            ),
        )
    }

    private var query: String? {
        guard let value = searchTextController.value?
            .trimmingCharacters(
                in: .whitespacesAndNewlines,
            ),
            !value.isEmpty
        else {
            return nil
        }
        return value
    }

    var filteredTemplates: [UltrasoundExaminationReadyMadeTemplate] {
        let templates: [UltrasoundExaminationReadyMadeTemplate]
        switch state {
        case let state as ReadyMadeTemplateListSuccessState: templates = state.templates
        default: return []
        }
        guard let query else {
            return templates
        }

        return templates.filter { template in
            let values = [
                localizedExaminationTypeTitle(
                    for: template,
                ),
                String(
                    localized: template.localizedTitle,
                ),
                template.content,
            ]
            return values.contains { value in
                value.localizedCaseInsensitiveContains(
                    query,
                )
            }
        }
    }

    var emptyDescription: LocalizedStringResource {
        query == nil
            ? l10n[
                .readyMadeTemplateListEmptyDescription,
            ]
            : l10n[
                .readyMadeTemplateListSearchEmptyDescription,
            ]
    }

    private var typesById: [String: UltrasoundExaminationType] {
        container.ultrasoundExaminationTypesById
    }

    override func onInit() {
        loadTemplates()
    }

    override func onReappear() {
        switch state {
        case _ as ReadyMadeTemplateListLoadingState: loadTemplates()
        default: break
        }
    }

    func onTapBack() {
        analytics.buttonTapped(
            button: .readyMadeTemplateListBack,
        )
        cancelOperationTask()
        coordinator.pop()
    }

    func onTapRetry() {
        analytics.buttonTapped(
            button: .readyMadeTemplateListRetry,
        )
        loadTemplates()
    }

    func onFocusChanged(
        newFocus: ReadyMadeTemplateListFocus?,
    ) {
        focus = newFocus
    }

    func unfocus() {
        focus = nil
    }

    func onTapTemplate(
        template: UltrasoundExaminationReadyMadeTemplate,
    ) {
        analytics.buttonTapped(
            button: .readyMadeTemplateListTemplate,
        )
        coordinator.pop()
        arguments.onTemplateSelected(
            template,
        )
    }

    private func loadTemplates() {
        guard operationTask == nil else {
            return
        }
        emit(
            newState: ReadyMadeTemplateListLoadingState(),
        )
        performLocalOperation {
            try await self.container.templateRepository.getReadyMadeTemplates()
        } onSuccess: { templates in
            self.emit(
                newState: ReadyMadeTemplateListSuccessState(
                    templates: templates,
                ),
            )
        } onFailure: { error in
            self.emit(
                newState: ReadyMadeTemplateListErrorState(
                    error: error,
                ),
            )
            self.messager.showUnknownError(
                l10n: self.l10n,
            )
        }
    }

    private func localizedExaminationTypeTitle(
        for template: UltrasoundExaminationReadyMadeTemplate,
    ) -> String {
        guard let type = typesById[
            template.examinationType,
        ] else {
            return template.examinationType
        }
        return String(
            localized: type.localizedTitle,
        )
    }

    func examinationTypeTitle(
        for template: UltrasoundExaminationReadyMadeTemplate,
    ) -> LocalizedStringResource {
        LocalizedStringResource(
            stringLiteral: localizedExaminationTypeTitle(
                for: template,
            ),
        )
    }
}
