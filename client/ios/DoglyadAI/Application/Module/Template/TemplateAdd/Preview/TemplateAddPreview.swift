#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    #Preview(
        "01 TemplateAddInitialState EditableForm",
    ) {
        TemplateAddPreviewView(
            state: TemplateAddInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "02 TemplateAddInitialState EditableForm ScrollEnd",
    ) {
        TemplateAddPreviewView(
            state: TemplateAddInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewScrollToEnd()
    }

    #Preview(
        "03 TemplateAddInitialState FocusedName",
    ) {
        TemplateAddPreviewView(
            state: TemplateAddInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewFocus(
            value: TemplateAddFocus.name,
        )
    }

    #Preview(
        "04 TemplateAddInitialState FocusedContent",
    ) {
        TemplateAddPreviewView(
            state: TemplateAddInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewFocus(
            value: TemplateAddFocus.content,
        )
    }

    #Preview(
        "05 TemplateAddErrorState TemplateSaveFailed",
    ) {
        TemplateAddPreviewView(
            state: TemplateAddErrorState(
                error: URLError(
                    .notConnectedToInternet,
                ),
            ),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "06 TemplateAddErrorState TemplateSaveFailed ScrollEnd",
    ) {
        TemplateAddPreviewView(
            state: TemplateAddErrorState(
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
