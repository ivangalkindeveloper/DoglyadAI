#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    #Preview(
        "01 SelectUltrasoundExaminationTypeContentState FirstUse",
    ) {
        SelectUltrasoundExaminationTypePreviewView(
            state: SelectUltrasoundExaminationTypeContentState(),
            isRecentSectionVisible: false,
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "02 SelectUltrasoundExaminationTypeContentState FirstUse ScrollEnd",
    ) {
        SelectUltrasoundExaminationTypePreviewView(
            state: SelectUltrasoundExaminationTypeContentState(),
            isRecentSectionVisible: false,
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewScrollToEnd()
    }

    #Preview(
        "03 SelectUltrasoundExaminationTypeContentState MaximumRecentTypes",
    ) {
        SelectUltrasoundExaminationTypePreviewView(
            state: SelectUltrasoundExaminationTypeContentState(),
            isRecentSectionVisible: true,
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
    }

    #Preview(
        "04 SelectUltrasoundExaminationTypeContentState MaximumRecentTypes ScrollEnd",
    ) {
        SelectUltrasoundExaminationTypePreviewView(
            state: SelectUltrasoundExaminationTypeContentState(),
            isRecentSectionVisible: true,
        ).previewable(
            container: ModulePreviewFactory.makeContainer(),
        )
        .previewScrollToEnd()
    }
#endif
