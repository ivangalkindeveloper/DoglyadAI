import Combine
import DoglyadAIUI
import SwiftUI

@MainActor
final class AboutViewModel: DModuleViewModel<any AboutStateProtocol> {
    private let contactEmail: String
    private let version: String
    let versionDescription: String

    init(
        container: DependencyContainer,
        router: DRouter,
        getSubscriptionStatus: @escaping () -> SubscriptionStatus?,
        observeSubscriptionStatus: @escaping (@escaping (SubscriptionStatus?) -> Void) -> AnyCancellable,
        onSubscriptionStatusUpdated: @escaping (SubscriptionStatus?) -> Void,
        getSettingsAI: @escaping () -> SettingsAI,
        onRefreshSubscriptionStatus: @escaping () async -> Void,
    ) {
        contactEmail = container.applicationConfig.contactEmail
        version = container.version
        versionDescription = "\(container.l10n.text(key: .aboutVersionLabel)): \(container.version)"
        super.init(
            state: AboutDefaultState(),
            container: container,
            router: router,
            getSubscriptionStatus: getSubscriptionStatus,
            observeSubscriptionStatus: observeSubscriptionStatus,
            getSettingsAI: getSettingsAI,
            onRefreshSubscriptionStatus: onRefreshSubscriptionStatus,
            onSubscriptionStatusUpdated: onSubscriptionStatusUpdated,
            analyticsDestination: .bottomSheet(
                .about,
            ),
        )
    }

    func onTapEmail() {
        analytics.buttonTapped(
            button: .aboutEmail,
        )
    }

    func contactAttributedText(
        theme: DTheme,
    ) -> AttributedString {
        var description = AttributedString(
            l10n.text(
                key: .aboutContactDescription,
            ),
        )
        description.font = theme.typography.textSmall
        description.foregroundColor = theme.color.grayscaleHeader
        var email = AttributedString(
            contactEmail,
        )
        email.font = theme.typography.textSmall
        email.foregroundColor = theme.color.primaryDefault
        email.link = URL(
            string: "mailto:\(contactEmail)",
        )
        return description + " " + email
    }
}
