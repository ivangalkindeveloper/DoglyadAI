#if DEBUG
    import DoglyadAIUI
    import SwiftUI

    struct ApplicationSplashPreviewView: View {
        private let error: Error
        private var isRetrying = false

        init(
            error: Error,
            isRetrying: Bool = false,
        ) {
            self.error = error
            self.isRetrying = isRetrying
        }

        var body: some View {
            let model = ApplicationRootViewModel()
            let failure = ApplicationRootErrorState(
                error: error,
            )
            if isRetrying {
                model.emit(
                    newState: ApplicationRootLoadingState(
                        previousFailure: failure,
                    ),
                )
            } else {
                model.emit(
                    newState: failure,
                )
            }
            return ErrorRootView(
                error: error,
                analytics: nil,
            )
            .environmentObject(
                model,
            )
            .environment(
                \.locale,
                Locale(
                    identifier: "ru",
                ),
            )
            .dThemeWrapper()
            .allowsHitTesting(
                false,
            )
        }
    }
#endif
