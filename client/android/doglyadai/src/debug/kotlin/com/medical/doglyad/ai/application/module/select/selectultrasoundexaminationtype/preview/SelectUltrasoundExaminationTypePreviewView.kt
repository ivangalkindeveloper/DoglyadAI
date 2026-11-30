package com.medical.doglyad.ai.module.selectultrasoundexaminationtype

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.domain.UltrasoundExaminationRecentTypes
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun SelectUltrasoundExaminationTypePreviewView(
    state: SelectUltrasoundExaminationTypeStateInterface,
    isRecentSectionVisible: Boolean = true,
    isScrollEnd: Boolean = false,
) {
    val context = LocalContext.current
    val factory = remember {
        ModulePreviewFactory(
            context,
        )
    }
    val model =
        remember(
            state,
            isRecentSectionVisible,
        ) {
            val selected = factory.examinationType.takeIf { isRecentSectionVisible }
            val ids =
                if (selected == null) emptyList()
                else
                    listOf(
                        selected.id,
                    ) +
                        factory.container.ultrasoundExaminationTypesById.keys
                            .sorted()
                            .filter { it != selected.id }
                            .take(
                                UltrasoundExaminationRecentTypes.maximumCount -
                                    1,
                            )
            SelectUltrasoundExaminationTypeViewModel(
                    arguments =
                        SelectUltrasoundExaminationTypeArguments(
                            selected,
                        ) {
                            error(
                                "Fixed preview must not save",
                            )
                        },
                    container = factory.container,
                    router = factory.router,
                    messager = factory.messager,
                    getSettingsAI = factory.getSettingsAI,
                    getSubscriptionStatus =
                        factory.getSubscriptionStatus,
                    observeSubscriptionStatus =
                        factory.observeSubscriptionStatus,
                    onSubscriptionStatusUpdated =
                        factory.onSubscriptionStatusUpdated,
                    onRefreshSubscriptionStatus =
                        factory.onRefreshSubscriptionStatus,
                )
                .apply {
                    preparePreview(
                        state.copy(
                            recentTypeIds = ids,
                            currentValue = selected,
                        ),
                    )
                }
        }
    DThemeWrapperModifier {
        CompositionLocalProvider(
            LocalDPreviewScrollEnd provides isScrollEnd,
        ) {
            SelectUltrasoundExaminationTypeBottomSheetView(
                model,
            )
        }
    }
}
