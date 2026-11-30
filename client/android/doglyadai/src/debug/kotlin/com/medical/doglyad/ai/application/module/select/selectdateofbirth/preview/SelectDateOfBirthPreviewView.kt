package com.medical.doglyad.ai.module.selectdateofbirth

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory
import java.time.LocalDate

@Composable
fun SelectDateOfBirthPreviewView() {
    val context = LocalContext.current
    val factory = remember {
        ModulePreviewFactory(
            context,
        )
    }
    val model = remember {
        SelectDateOfBirthViewModel(
                arguments =
                    SelectDateOfBirthArguments(
                        LocalDate.of(
                            1990,
                            1,
                            1,
                        ),
                    ) {},
                container = factory.container,
                router = factory.router,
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
                    state.value,
                )
            }
    }
    DThemeWrapperModifier {
        SelectDateOfBirthBottomSheetView(
            model,
        )
    }
}
