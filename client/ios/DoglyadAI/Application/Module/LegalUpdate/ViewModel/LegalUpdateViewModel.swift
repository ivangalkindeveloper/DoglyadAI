import Combine
import DoglyadAIUI
import Foundation
import Router
import SwiftUI

@MainActor
final class LegalUpdateViewModel: DModuleViewModel<any LegalUpdateStateProtocol> {
    @Published var isLegalAccepted = false
    private let messager: DMessager?

    init(
        container: DependencyContainer,
        messager: DMessager? = nil,
        router: DRouter,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
    ) {
        self.messager = messager
        super.init(
            state: LegalUpdateAwaitingAcceptanceState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .screen(
                .legalUpdate,
            ),
        )
    }

    func legalAttributedText(
        theme: DTheme,
        locale: Locale,
    ) -> AttributedString {
        let typography: DTypography = theme.typography
        let color: DColor = theme.color

        var accept = AttributedString(
            localizedResource(
                resource: container.l10n[
                    .onBoardingLegalAcceptDescription,
                ],
                locale: locale,
            ),
        )
        accept.font = typography.textSmall
        accept.foregroundColor = color.grayscaleHeader

        var privacy = AttributedString(
            localizedResource(
                resource: container.l10n[
                    .onBoardingPrivacyPolicyLabel,
                ],
                locale: locale,
            ),
        )
        privacy.font = typography.textSmall
        privacy.foregroundColor = color.primaryDefault
        privacy.link = URL(
            string: AttributedLinks.privacy.rawValue,
        )

        var and = AttributedString(
            localizedResource(
                resource: container.l10n[
                    .onBoardingLegalAcceptAndDescription,
                ],
                locale: locale,
            ),
        )
        and.font = typography.textSmall
        and.foregroundColor = color.grayscaleHeader

        var terms = AttributedString(
            localizedResource(
                resource: container.l10n[
                    .onBoardingTermsAndConditionsLabel,
                ],
                locale: locale,
            ),
        )
        terms.font = typography.textSmall
        terms.foregroundColor = color.primaryDefault
        terms.link = URL(
            string: AttributedLinks.terms.rawValue,
        )

        return accept + privacy + and + terms
    }

    func onLegalAcceptedChanged(
        isAccepted: Bool,
    ) {
        analytics.buttonTapped(
            button: .legalUpdateLegalToggle,
            parameters: AnalyticsParameters(
                values: [
                    .result: .bool(
                        isAccepted,
                    ),
                ],
            ),
        )
        animate {
            isLegalAccepted = isAccepted
        }
    }

    func onLegalAttributedEnvironment(
        url: URL,
    ) -> OpenURLAction.Result {
        switch AttributedLinks(
            rawValue: url.absoluteString,
        ) {
        case .privacy:
            onTapPrivacyPolicy()
            return .handled
        case .terms:
            onTapTermsAndConditions()
            return .handled
        case .none:
            return .systemAction
        }
    }

    func onTapPrivacyPolicy() {
        analytics.buttonTapped(
            button: .legalUpdatePrivacyPolicy,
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

    enum AttributedLinks: String {
        case privacy, terms
    }

    func onTapTermsAndConditions() {
        analytics.buttonTapped(
            button: .legalUpdateTermsAndConditions,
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

    func onTapAccept() {
        guard isLegalAccepted else {
            return
        }

        analytics.buttonTapped(
            button: .legalUpdateAccept,
        )
        performLocalOperation {
            try await self.container.sharedRepository.acceptLegal(
                documentDate: self.container.applicationConfig.legal.legalDate,
            )
        } onSuccess: { _ in
            self.coordinator.root(
                screen: .scan,
                isAnimated: true,
            )
        } onFailure: { error in
            self.emit(
                newState: LegalUpdateErrorState(
                    error: error,
                ),
            )
            self.messager?.showUnknownError(
                l10n: self.container.l10n,
            )
        }
    }

    fileprivate func localizedResource(
        resource: LocalizedStringResource,
        locale: Locale,
    ) -> String {
        var resource = resource
        resource.locale = locale
        return String(
            localized: resource,
        )
    }
}
