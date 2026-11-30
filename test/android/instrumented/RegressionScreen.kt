package com.medical.doglyad.ai.tests

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import com.medical.doglyad.ai.ui.*

@Composable
fun RegressionScreen(
    fixture: AndroidTestModuleFactory,
    content: @Composable () -> Unit,
) {
    DThemeWrapperModifier {
        CompositionLocalProvider(
            LocalDMessager provides fixture.messager,
        ) {
            content()
            DMessageView(
                fixture.messager,
                isPersistent = true,
            )
        }
    }
}
