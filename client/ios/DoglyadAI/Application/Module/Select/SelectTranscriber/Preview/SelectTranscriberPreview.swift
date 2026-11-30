#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    #Preview(
        "01 SelectTranscriberInitialState AvailableTranscribers",
    ) {
        SelectTranscriberPreviewView(
            state: SelectTranscriberInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "02 SelectTranscriberInitialState AvailableTranscribers ScrollEnd",
    ) {
        SelectTranscriberPreviewView(
            state: SelectTranscriberInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewScrollToEnd()
    }
    #Preview(
        "03 SelectTranscriberInitialState LocalEngineUnavailable",
    ) {
        SelectTranscriberPreviewView(
            isLocalAvailable: false,
            state: SelectTranscriberInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "04 SelectTranscriberInitialState LocalEngineUnavailable ScrollEnd",
    ) {
        SelectTranscriberPreviewView(
            isLocalAvailable: false,
            state: SelectTranscriberInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewScrollToEnd()
    }

    #Preview(
        "05 SelectTranscriberInitialState SFSpeechRecognizer",
    ) {
        SelectTranscriberPreviewView(
            systemTranscriber: .sfSpeechRecognizer,
            state: SelectTranscriberInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "06 SelectTranscriberInitialState SFSpeechRecognizer ScrollEnd",
    ) {
        SelectTranscriberPreviewView(
            systemTranscriber: .sfSpeechRecognizer,
            state: SelectTranscriberInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewScrollToEnd()
    }

#endif
