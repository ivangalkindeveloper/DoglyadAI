#if DEBUG
    import DoglyadAIUI
    import SwiftUI

    #Preview(
        "01 ErrorPaginationView NextPageLoadFailed",
    ) {
        ErrorPaginationView(
            description: L10NPreviewFactory.make().text(
                key: .errorUnknownDescription,
            ),
            onRetry: {},
        )
        .padding(
            16,
        )
        .dThemeWrapper()
        .localization(
            l10n: L10NPreviewFactory.make(),
        )
    }
#endif
