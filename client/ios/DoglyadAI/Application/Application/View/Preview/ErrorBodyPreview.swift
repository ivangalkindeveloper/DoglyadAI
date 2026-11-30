#if DEBUG
    import DoglyadAIUI
    import SwiftUI

    #Preview(
        "01 ErrorBodyView ContentLoadFailed",
    ) {
        ErrorBodyView(
            description: L10NPreviewFactory.make().text(
                key: .errorUnknownDescription,
            ),
        )
        .padding(
            16,
        )
        .dThemeWrapper()
    }
#endif
