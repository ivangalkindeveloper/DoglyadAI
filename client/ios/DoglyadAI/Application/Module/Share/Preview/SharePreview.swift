#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    #Preview(
        "01 ShareInitialState AvailableActions",
    ) {
        SharePreviewView(
            state: ShareInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "02 ShareLoadingState PreparingDocument",
    ) {
        SharePreviewView(
            state: ShareLoadingState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "03 ShareErrorState DocumentPreparationFailed",
    ) {
        SharePreviewView(
            state: ShareErrorState(
                error: URLError(
                    .notConnectedToInternet,
                ),
            ),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }
    #Preview(
        "04 ShareInitialState NoWorkEmail",
    ) {
        SharePreviewView(
            state: ShareInitialState(),
            userEmail: nil,
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "05 ShareInitialState EmailRequiresPro",
    ) {
        SharePreviewView(
            state: ShareInitialState(),
            availability: .offered,
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "06 ShareInitialState EmailUnavailable",
    ) {
        SharePreviewView(
            state: ShareInitialState(),
            availability: .unavailable,
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

#endif
