#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    #Preview(
        "01 StorageClearProtocolsDefaultState ConfirmDeletion",
    ) {
        StorageClearProtocolsPreviewView(
            state: StorageClearProtocolsDefaultState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }
#endif
