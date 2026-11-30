#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    #Preview(
        "01 WorkSettingsInitialState WorkPreferences",
    ) {
        WorkSettingsPreviewView(
            state: WorkSettingsInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "02 WorkSettingsInitialState WorkPreferences ScrollEnd",
    ) {
        WorkSettingsPreviewView(
            state: WorkSettingsInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewScrollToEnd()
    }

    #Preview(
        "03 WorkSettingsInitialState FocusedEmail",
    ) {
        WorkSettingsPreviewView(
            state: WorkSettingsInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewFocus(
            value: WorkSettingsFocus.email,
        )
    }

    #Preview(
        "04 WorkSettingsInitialState PatientConsentDisabled",
    ) {
        WorkSettingsPreviewView(
            state: WorkSettingsInitialState(),
            isNeedPatientConsent: false,
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "05 WorkSettingsInitialState PatientConsentDisabled ScrollEnd",
    ) {
        WorkSettingsPreviewView(
            state: WorkSettingsInitialState(),
            isNeedPatientConsent: false,
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewScrollToEnd()
    }

    #Preview(
        "06 WorkSettingsErrorState PreferencesSaveFailed",
    ) {
        WorkSettingsPreviewView(
            state: WorkSettingsErrorState(
                error: URLError(
                    .notConnectedToInternet,
                ),
            ),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "07 WorkSettingsErrorState PreferencesSaveFailed ScrollEnd",
    ) {
        WorkSettingsPreviewView(
            state: WorkSettingsErrorState(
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
