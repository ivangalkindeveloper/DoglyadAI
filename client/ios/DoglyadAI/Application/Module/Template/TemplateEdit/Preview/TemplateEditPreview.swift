#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    #Preview(
        "01 TemplateEditInitializationErrorState TemplateReadFailed",
    ) {
        TemplateEditPreviewView(
            state: TemplateEditInitializationErrorState(
                error: URLError(
                    .notConnectedToInternet,
                ),
            ),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "02 TemplateEditInitializationErrorState TemplateReadFailed ScrollEnd",
    ) {
        TemplateEditPreviewView(
            state: TemplateEditInitializationErrorState(
                error: URLError(
                    .notConnectedToInternet,
                ),
            ),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewScrollToEnd()
    }

    #Preview(
        "03 TemplateEditInitialState EditableTemplate",
    ) {
        TemplateEditPreviewView(
            state: TemplateEditInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "04 TemplateEditInitialState EditableTemplate ScrollEnd",
    ) {
        TemplateEditPreviewView(
            state: TemplateEditInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewScrollToEnd()
    }

    #Preview(
        "05 TemplateEditInitialState FocusedName",
    ) {
        TemplateEditPreviewView(
            state: TemplateEditInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewFocus(
            value: TemplateEditFocus.name,
        )
    }

    #Preview(
        "06 TemplateEditInitialState FocusedContent",
    ) {
        TemplateEditPreviewView(
            state: TemplateEditInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewFocus(
            value: TemplateEditFocus.content,
        )
    }

    #Preview(
        "07 TemplateEditErrorState TemplateOperationFailed",
    ) {
        TemplateEditPreviewView(
            state: TemplateEditErrorState(
                error: URLError(
                    .notConnectedToInternet,
                ),
            ),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "08 TemplateEditErrorState TemplateOperationFailed ScrollEnd",
    ) {
        TemplateEditPreviewView(
            state: TemplateEditErrorState(
                error: URLError(
                    .notConnectedToInternet,
                ),
            ),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewScrollToEnd()
    }
#endif
