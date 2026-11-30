#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    #Preview(
        "01 TemplateDeleteDefaultState ConfirmDeletion",
    ) {
        TemplateDeletePreviewView(
            state: TemplateDeleteDefaultState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }
#endif
