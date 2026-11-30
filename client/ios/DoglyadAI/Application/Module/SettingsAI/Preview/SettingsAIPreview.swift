#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    #Preview(
        "01 SettingsAIInitialState CurrentPreferences",
    ) {
        SettingsAIPreviewView(
            state: SettingsAIInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "02 SettingsAIInitialState CurrentPreferences ScrollEnd",
    ) {
        SettingsAIPreviewView(
            state: SettingsAIInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewScrollToEnd()
    }

    #Preview(
        "03 SettingsAIInitialState FocusedTemperature",
    ) {
        SettingsAIPreviewView(
            state: SettingsAIInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewFocus(
            value: SettingsAIFocus.temperature,
        )
    }

    #Preview(
        "04 SettingsAIInitialState FocusedLength",
    ) {
        SettingsAIPreviewView(
            state: SettingsAIInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewFocus(
            value: SettingsAIFocus.length,
        )
    }

    #Preview(
        "05 SettingsAIInitialState TOneServerParsing",
    ) {
        SettingsAIPreviewView(
            state: SettingsAIInitialState(),
            transcriberType: .tOne,
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "06 SettingsAIInitialState TOneServerParsing ScrollEnd",
    ) {
        SettingsAIPreviewView(
            state: SettingsAIInitialState(),
            transcriberType: .tOne,
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        ).previewScrollToEnd()
    }

    #Preview(
        "07 SettingsAIErrorState PreferencesSaveFailed",
    ) {
        SettingsAIPreviewView(
            state: SettingsAIErrorState(
                error: URLError(
                    .notConnectedToInternet,
                ),
            ),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "08 SettingsAIErrorState PreferencesSaveFailed ScrollEnd",
    ) {
        SettingsAIPreviewView(
            state: SettingsAIErrorState(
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
