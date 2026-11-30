import Combine
import DoglyadAINetwork
import DoglyadAIUI
import Foundation
import Handler
import Router
import SwiftUI

@MainActor
final class TemplateListViewModel: DModuleViewModel<any TemplateListStateProtocol> {
    private let messager: DMessager

    init(
        messager: DMessager,
        container: DependencyContainer,
        router: DRouter,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
    ) {
        self.messager = messager
        super.init(
            state: TemplateListInitialState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .screen(
                .templateList,
            ),
        )
    }

    override func onInit() {
        loadTemplates()
    }

    override func onReappear() {
        loadTemplates()
    }

    func onTapRetry() {
        loadTemplates()
    }

    func onTapBack() {
        analytics.buttonTapped(
            button: .templateListBack,
        )
        cancelOperationTask()
        coordinator.pop()
    }

    func onTapAdd() {
        analytics.buttonTapped(
            button: .templateListAdd,
        )
        coordinator.screen(
            screen: .templateAdd,
            arguments: TemplateAddArguments(
                onTemplatesChanged: { [weak self] in
                    self?.loadTemplates()
                },
            ),
        )
    }

    func onTapTemplate(
        template: UltrasoundExaminationTemplate,
    ) {
        analytics.buttonTapped(
            button: .templateListTemplate,
        )
        coordinator.screen(
            screen: .templateEdit,
            arguments: TemplateEditArguments(
                templateId: template.id,
                onTemplatesChanged: { [weak self] in
                    self?.loadTemplates()
                },
            ),
        )
    }

    private func loadTemplates() {
        cancelOperationTask()
        performLocalOperation {
            try await self.container.templateRepository.getTemplates(
                ultrasoundExaminationTypesById: self.container.ultrasoundExaminationTypesById,
            )
        } onSuccess: { templates in
            self.emit(
                newState: templates.isEmpty ? TemplateListEmptyState() : TemplateListContentState(
                    templates: templates,
                ),
            )
        } onFailure: { error in
            switch self.state {
            case _ as TemplateListContentState: break
            default:
                self.emit(
                    newState: TemplateListErrorState(
                        error: error,
                    ),
                )
            }
            self.messager.showUnknownError(
                l10n: self.l10n,
            )
        }
    }
}
