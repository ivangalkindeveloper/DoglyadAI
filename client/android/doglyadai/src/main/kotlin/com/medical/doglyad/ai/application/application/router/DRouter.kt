package com.medical.doglyad.ai.application.router

import io.ivangalkindeveloper.router.Router

typealias DRouter = Router<ScreenType, SheetType, FullScreenCoverType>

val LocalDRouter =
    androidx.compose.runtime.staticCompositionLocalOf<DRouter> {
        error(
            "DRouter is provided by MainRootView",
        )
    }
