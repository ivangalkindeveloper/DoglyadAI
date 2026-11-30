import DoglyadAIUI
import SwiftUI

struct PaidBadgeModifier: ViewModifier {
    @EnvironmentObject private var l10n: L10N
    private let availability: SubscriptionFeatureAvailability

    init(
        availability: SubscriptionFeatureAvailability,
    ) {
        self.availability = availability
    }

    @ViewBuilder
    func body(
        content: Content,
    ) -> some View {
        switch availability {
        case .unavailable:
            EmptyView()
        case .offered:
            DBadge(
                title: l10n[
                    .subscriptionProLabel,
                ],
                isShimmering: true,
            ) {
                content
            }
        case .available:
            content
        }
    }
}
