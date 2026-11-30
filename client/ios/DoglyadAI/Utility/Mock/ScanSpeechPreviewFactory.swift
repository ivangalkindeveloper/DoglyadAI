#if DEBUG
    import Combine
    import DoglyadAISpeech
    import DoglyadAIUI
    import Foundation

    @MainActor
    enum ScanSpeechPreviewFactory {
        static func makeContainer() -> DependencyContainer {
            DependencyContainer.makePreviewable(
                l10n: L10NPreviewFactory.make(),
            )
        }

        static func makeViewModel(
            container: DependencyContainer,
            messager: DMessager,
            router: DRouter,
            speechController: (any DSpeechControllerProtocol)? = nil,
        ) -> ScanSpeechViewModel {
            ScanSpeechViewModel(
                container: container,
                speechController: speechController,
                router: router,
                getSubscriptionStatus: {
                    nil
                },
                observeSubscriptionStatus: { _ in
                    AnyCancellable {}
                },
                onSubscriptionStatusUpdated: { _ in },
                getSettingsAI: {
                    container.initialSettingsAI
                },
                onRefreshSubscriptionStatus: {},
                messager: messager,
                arguments: ScanSpeechArguments(
                    examinationType: container.ultrasoundExaminationTypeDefault,
                    onConfirm: { _ in
                        true
                    },
                ),
            )
        }
    }
#endif
