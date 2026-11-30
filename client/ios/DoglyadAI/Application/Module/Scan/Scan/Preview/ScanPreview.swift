#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    #Preview(
        "01 ScanInitialState BeforeDraftRestoration",
    ) {
        ScanPreviewView(
            state: ScanInitialState(),
            isDraftPresent: false,
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "02 ScanInitialState BeforeDraftRestoration ScrollEnd",
    ) {
        ScanPreviewView(
            state: ScanInitialState(),
            isDraftPresent: false,
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewScrollToEnd()
    }

    #Preview(
        "03 ScanInitializationErrorState DraftReadFailed",
    ) {
        ScanPreviewView(
            state: ScanInitializationErrorState(
                error: URLError(
                    .notConnectedToInternet,
                ),
            ),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "04 ScanInitializationErrorState DraftReadFailed ScrollEnd",
    ) {
        ScanPreviewView(
            state: ScanInitializationErrorState(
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
        "05 ScanInitialState RestoredDraft",
    ) {
        ScanPreviewView(
            state: ScanInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "06 ScanInitialState RestoredDraft ScrollEnd",
    ) {
        ScanPreviewView(
            state: ScanInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewScrollToEnd()
    }

    #Preview(
        "07 ScanInitialState FocusedExaminationNumber",
    ) {
        ScanPreviewView(
            state: ScanInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewFocus(
            value: ScanFocus.examinationNumber,
        )
    }

    #Preview(
        "08 ScanInitialState FocusedPatientName",
    ) {
        ScanPreviewView(
            state: ScanInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewFocus(
            value: ScanFocus.patientName,
        )
    }

    #Preview(
        "09 ScanInitialState FocusedPatientHeightCM",
    ) {
        ScanPreviewView(
            state: ScanInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewFocus(
            value: ScanFocus.patientHeightCM,
        )
    }

    #Preview(
        "10 ScanInitialState FocusedPatientWeightKG",
    ) {
        ScanPreviewView(
            state: ScanInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewFocus(
            value: ScanFocus.patientWeightKG,
        )
    }

    #Preview(
        "11 ScanInitialState FocusedPatientComplaints",
    ) {
        ScanPreviewView(
            state: ScanInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewFocus(
            value: ScanFocus.patientComplaints,
        )
    }

    #Preview(
        "12 ScanInitialState FocusedExaminationDescription",
    ) {
        ScanPreviewView(
            state: ScanInitialState(),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewFocus(
            value: ScanFocus.examinationDescription,
        )
    }

    #Preview(
        "13 ScanInitialState PatientNotPrepared",
    ) {
        ScanPreviewView(
            state: ScanInitialState(),
            isPatientPreparedForExamination: false,
        )
        .previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "14 ScanInitialState PatientNotPrepared ScrollEnd",
    ) {
        ScanPreviewView(
            state: ScanInitialState(),
            isPatientPreparedForExamination: false,
        )
        .previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewScrollToEnd()
    }

    #Preview(
        "15 ScanGenerationLoadingState GeneratingReport",
    ) {
        ScanPreviewView(
            state: ScanGenerationLoadingState(
                snapshot: ModulePreviewFactory.draft,
            ),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "16 ScanGenerationLoadingState GeneratingReport ScrollEnd",
    ) {
        ScanPreviewView(
            state: ScanGenerationLoadingState(
                snapshot: ModulePreviewFactory.draft,
            ),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewScrollToEnd()
    }

    #Preview(
        "17 ScanErrorState GenerationFailed",
    ) {
        ScanPreviewView(
            state: ScanErrorState(
                error: URLError(
                    .notConnectedToInternet,
                ),
            ),
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "18 ScanErrorState GenerationFailed ScrollEnd",
    ) {
        ScanPreviewView(
            state: ScanErrorState(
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
        "19 ScanMediaButtonView AddPhotos",
    ) {
        VStack {
            ScanMediaButtonView(
                action: {},
            )

            ScanMediaButtonView(
                isCompact: true,
                action: {},
            )
        }
        .padding()
        .dThemeWrapper()
        .localization(
            l10n: DependencyContainer.previewable.l10n,
        )
    }
#endif
