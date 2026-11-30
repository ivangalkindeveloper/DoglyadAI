#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    #Preview(
        "01 SelectTranscriptParserDefaultState AvailableParsers",
    ) {
        SelectTranscriptParserPreviewView(
            state: SelectTranscriptParserDefaultState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "02 SelectTranscriptParserDefaultState AvailableParsers ScrollEnd",
    ) {
        SelectTranscriptParserPreviewView(
            state: SelectTranscriptParserDefaultState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewScrollToEnd()
    }
    #Preview(
        "03 SelectTranscriptParserDefaultState LocalEngineUnavailable",
    ) {
        SelectTranscriptParserPreviewView(
            isLocalAvailable: false,
            state: SelectTranscriptParserDefaultState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "04 SelectTranscriptParserDefaultState LocalEngineUnavailable ScrollEnd",
    ) {
        SelectTranscriptParserPreviewView(
            isLocalAvailable: false,
            state: SelectTranscriptParserDefaultState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewScrollToEnd()
    }

#endif
