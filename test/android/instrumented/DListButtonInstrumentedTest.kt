package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.medical.doglyad.ai.ui.*
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class DListButtonInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun loadingKeepsAppearanceEnabledAndRejectsTheActionUntilCompletion() {
        var isLoading by
            mutableStateOf(
                true,
            )
        var count = 0
        compose.setContent {
            DThemeWrapperModifier {
                DListButton(
                    com.medical.doglyad.ai.ui.R.drawable
                        .send,
                    "Send",
                    { count++ },
                    isLoading = isLoading,
                    accessibilityIdentifier = "send",
                )
            }
        }
        compose
            .onNodeWithTag(
                "send",
            )
            .assertIsEnabled()
            .performClick()
        compose.runOnIdle {
            assertEquals(
                0,
                count,
            )
            isLoading = false
        }
        compose
            .onNodeWithTag(
                "send",
            )
            .assertIsEnabled()
            .performClick()
        compose.runOnIdle {
            assertEquals(
                1,
                count,
            )
        }
    }
}
