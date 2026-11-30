#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    #Preview(
        "01 StorageClearAllDefaultState ConfirmDeletion",
    ) {
        StorageClearAllPreviewView(
            state: StorageClearAllDefaultState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }
#endif
