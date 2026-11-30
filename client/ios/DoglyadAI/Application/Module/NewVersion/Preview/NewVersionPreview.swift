#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    #Preview(
        "01 NewVersionDefaultState MandatoryUpdate",
    ) {
        NewVersionPreviewView(
            state: NewVersionDefaultState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }
#endif
