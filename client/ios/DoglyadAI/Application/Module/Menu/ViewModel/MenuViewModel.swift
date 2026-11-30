import Combine
import DoglyadAINetwork
import DoglyadAIUI
import Foundation
import Handler
import NestedObservableObject
import Router
import SwiftUI

@MainActor
final class MenuViewModel: DModuleViewModel<any MenuStateProtocol> {
    init(
        messager _: DMessager,
        container: DependencyContainer,
        router: DRouter,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
    ) {
        super.init(
            state: MenuContentState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .screen(
                .menu,
            ),
        )
    }

    var historyDescription: LocalizedStringResource {
        guard let reportsCount = state.reportsCount else {
            return l10n[
                .menuHistoryPurposeDescription,
            ]
        }
        return reportsCount == 0 ? l10n[
            .menuHistoryEmptyDescription,
        ] : l10n.resource(
            key: .menuHistoryDescription,
            values: [.count: String(
                reportsCount,
            )],
        )
    }

    override func onInit() {
        loadHistoryCount()
    }

    override func onReappear() {
        loadHistoryCount()
    }

    override func onDisappear() {
        super.onDisappear()
        lastTask?.cancel()
    }

    func onTapBack() {
        lastTask?.cancel()
        analytics.buttonTapped(
            button: .menuBack,
        )
        coordinator.pop()
    }

    func onTapHistory() {
        analytics.buttonTapped(
            button: .menuHistory,
            parameters: AnalyticsParameters(
                values: [
                    .itemCount: .int(
                        state.reportsCount ?? 0,
                    ),
                ],
            ),
        )
        coordinator.screen(
            screen: .history,
        )
    }

    func onTapTemplates() {
        analytics.buttonTapped(
            button: .menuTemplates,
        )
        coordinator.screen(
            screen: .templateList,
        )
    }

    func onTapWorkSettings() {
        analytics.buttonTapped(
            button: .menuWorkSettings,
        )
        coordinator.screen(
            screen: .workSettings,
        )
    }

    func onTapSettingsAI() {
        analytics.buttonTapped(
            button: .menuSettingsAI,
        )
        coordinator.screen(
            screen: .settingsAI,
        )
    }

    func onTapSubscription() {
        analytics.buttonTapped(
            button: .menuSubscription,
            parameters: .subscription(
                type: subscriptionStatus?.type,
            ),
        )
        coordinator.screen(
            screen: .subscriptionManage,
        )
    }

    func onTapStorage() {
        analytics.buttonTapped(
            button: .menuStorage,
        )
        coordinator.screen(
            screen: .storage,
        )
    }

    func onTapPrivacyPolicy() {
        analytics.buttonTapped(
            button: .menuPrivacyPolicy,
        )
        coordinator.sheet(
            sheet: .webDocument,
            arguments: WebDocumentArguments(
                url: container.applicationConfig.legal.privacyPolicyUrl,
                title: container.l10n[
                    .privacyPolicyTitle,
                ],
            ),
        )
    }

    func onTapTermsAndConditions() {
        analytics.buttonTapped(
            button: .menuTermsAndConditions,
        )
        coordinator.sheet(
            sheet: .webDocument,
            arguments: WebDocumentArguments(
                url: container.applicationConfig.legal.termsAndConditionsUrl,
                title: container.l10n[
                    .termsAndConditionsTitle,
                ],
            ),
        )
    }

    func onTapAboutApp() {
        analytics.buttonTapped(
            button: .menuAbout,
        )
        coordinator.sheet(
            sheet: .about,
        )
    }

    private func loadHistoryCount() {
        lastTask?.cancel()
        handle {
            try await self.container.ultrasoundReportRepository.getReportsCount()
        } onMainSuccess: { count in
            guard !Task.isCancelled else {
                return
            }
            self.emit(
                newState: self.state.copyWith(
                    reportsCount: .some(
                        count,
                    ),
                ),
            )
        } onMainUnknownError: { _ in
        }
    }
}
