#if DEBUG
    import DoglyadAIUI
    import Router
    import SwiftUI

    struct PreviewableModifier: ViewModifier {
        private let container: DependencyContainer?
        private let router: DRouter?

        init(
            container: DependencyContainer?,
            router: DRouter?,
        ) {
            self.container = container
            self.router = router
        }

        @ViewBuilder
        func body(
            content: Content,
        ) -> some View {
            let container = container ?? DependencyContainer.previewable

            content
                .environmentObject(
                    router ?? DRouter(
                        initialRoute: RouteScreen(
                            type: .onBoarding,
                            arguments: nil,
                        ),
                    ),
                )
                .dMessage(
                    isPersistent: true,
                )
                .dThemeWrapper()
                .environmentObject(
                    ApplicationRootViewModel(),
                )
                .environmentObject(
                    container,
                )
                .localization(
                    l10n: container.l10n,
                )
                .environmentObject(
                    UltrasoundRootViewModel(
                        container: container,
                    ),
                )
                .environmentObject(
                    SubscriptionRootViewModel(
                        container: container,
                    ),
                )
        }
    }

#endif
