import DoglyadAIUI
import SwiftUI

extension View {
    #if DEBUG
        func previewFocus(
            value: some Hashable,
        ) -> some View {
            modifier(
                DPreviewFocusModifier(
                    value: value,
                ),
            )
        }

        func previewScrollToEnd() -> some View {
            defaultScrollAnchor(
                .bottomLeading,
                for: .initialOffset,
            )
            .overlay(
                alignment: .topLeading,
            ) {
                PreviewScrollEndView()
                    .frame(
                        width: 1,
                        height: 1,
                    )
                    .allowsHitTesting(
                        false,
                    )
            }
            .environment(
                \.isPreviewScrollEnd,
                true,
            )
        }

        func previewMessage(
            type: DMessageType,
            title: L10NKey?,
            description: L10NKey? = nil,
        ) -> some View {
            modifier(
                PreviewMessageModifier(
                    type: type,
                    title: title,
                    description: description,
                ),
            )
        }

        func previewError(
            isPresented: Bool,
            description: String? = nil,
        ) -> some View {
            modifier(
                PreviewErrorModifier(
                    isPresented: isPresented,
                    description: description,
                ),
            )
        }

        func previewable(
            container: DependencyContainer? = nil,
            router: DRouter? = nil,
        ) -> some View {
            modifier(
                PreviewableModifier(
                    container: container,
                    router: router,
                ),
            )
        }
    #endif

    func localization(
        l10n: L10N,
    ) -> some View {
        environmentObject(
            l10n,
        )
        .environment(
            \.locale,
            l10n.locale,
        )
    }

    func paidBadge(
        availability: SubscriptionFeatureAvailability,
    ) -> some View {
        modifier(
            PaidBadgeModifier(
                availability: availability,
            ),
        )
    }
}
