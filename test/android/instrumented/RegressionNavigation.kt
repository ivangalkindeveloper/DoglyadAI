package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.ui.*
import io.ivangalkindeveloper.router.compose.RouterBuilderProtocol

@Composable
fun RegressionNavigation(
    fixture: AndroidTestModuleFactory,
    builder: RouterBuilderProtocol<ScreenType, SheetType, FullScreenCoverType> =
        remember(
            fixture,
        ) {
            RouterBuilder(
                fixture.router,
                fixture.moduleStores,
            )
        },
) {
    val state by fixture.router.state.collectAsState()
    DThemeWrapperModifier {
        CompositionLocalProvider(
            com.medical.doglyad.ai.core.LocalDependencyContainer provides
                fixture.container,
            LocalDRouter provides fixture.router,
            com.medical.doglyad.ai.application.viewmodel.ultrasound
                .LocalUltrasoundRootViewModel provides
                fixture.ultrasound,
            com.medical.doglyad.ai.application.viewmodel.subscription
                .LocalSubscriptionRootViewModel provides
                fixture.subscription,
            LocalDMessager provides fixture.messager,
            LocalDMessagePersistence provides true,
        ) {
            DRouterView(
                fixture.router,
                builder,
            )
            if (state.sheetEntry == null && state.fullScreenCoverEntry == null)
                DMessageView(
                    fixture.messager,
                )
        }
    }
}
