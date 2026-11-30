package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.medical.doglyad.ai.ui.*
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class DButtonInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun loadingActionRemainsEnabledAndRejectsDuplicateTap() {
        var count = 0
        compose.setContent {
            DThemeWrapperModifier {
                DButton(
                    title = "Generate",
                    action = { count++ },
                    isLoading = true,
                    accessibilityIdentifier = "generate",
                )
            }
        }
        compose
            .onNodeWithTag(
                "generate",
            )
            .assertIsEnabled()
            .performClick()
        assertEquals(
            0,
            count,
        )
    }

    @Test
    fun validationDisablesAction() {
        compose.setContent {
            DThemeWrapperModifier {
                DButton(
                    title = "Generate",
                    action = {},
                    isDisabled = true,
                    accessibilityIdentifier = "generate",
                )
            }
        }
        compose
            .onNodeWithTag(
                "generate",
            )
            .assertIsNotEnabled()
    }
}
