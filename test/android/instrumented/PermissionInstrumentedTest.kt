package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.SheetType
import com.medical.doglyad.ai.module.permission.*
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class PermissionInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun settingsActionUsesThePlatformCallbackAndBackOnlyDismissesTheSheet() {
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
            )
        var settingsCalls = 0
        val models =
            PermissionArguments.Kind.entries.map { kind ->
                PermissionViewModel(
                    arguments =
                        PermissionArguments(
                            kind,
                        ),
                    openSettings = { settingsCalls++ },
                    container = fixture.container,
                    router = fixture.router,
                    getSettingsAI = fixture.getSettingsAI,
                    getSubscriptionStatus =
                        fixture.getSubscriptionStatus,
                    observeSubscriptionStatus =
                        fixture.observeSubscriptionStatus,
                    onSubscriptionStatusUpdated =
                        fixture.onSubscriptionStatusUpdated,
                    onRefreshSubscriptionStatus =
                        fixture.onRefreshSubscriptionStatus,
                )
            }
        var index by
            mutableIntStateOf(
                0,
            )
        compose.setContent {
            DThemeWrapperModifier {
                PermissionBottomSheetView(
                    models[index],
                )
            }
        }
        models.forEachIndexed { position, model ->
            compose.runOnIdle {
                index = position
                model.coordinator.sheet(
                    SheetType.permissionCamera,
                )
            }
            compose
                .onNodeWithText(
                    model.title,
                )
                .assertIsDisplayed()
            compose
                .onNodeWithText(
                    model.description,
                )
                .assertIsDisplayed()
            compose
                .onNodeWithTag(
                    "permission.openSettings",
                )
                .assertIsEnabled()
                .performClick()
            compose.runOnIdle {
                assertEquals(
                    position + 1,
                    settingsCalls,
                )
                assertNotNull(
                    fixture.router.sheet,
                )
            }
            compose
                .onNodeWithTag(
                    "bottomSheet.close",
                )
                .performClick()
            compose.runOnIdle {
                assertNull(
                    fixture.router.sheet,
                )
            }
        }
        assertEquals(
            fixture.l10n[L10NKey.permissionCameraTitle],
            models[0].title,
        )
    }
}
