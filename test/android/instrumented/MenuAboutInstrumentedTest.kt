package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.text.*
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.module.about.*
import com.medical.doglyad.ai.module.menu.*
import com.medical.doglyad.ai.module.webdocument.*
import com.medical.doglyad.ai.ui.*
import io.ivangalkindeveloper.router.*
import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class MenuAboutInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun supplementaryCountDoesNotBlockNavigationAndPublishesIntoTheVisibleCard() {
        val gate = CompletableDeferred<Int>()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeReportRepository = {
                    MenuReportRepositoryDouble(
                        it,
                    ) {
                        gate.await()
                    }
                },
            )
        val model =
            MenuViewModel(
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
        render(
            model,
        )
        compose
            .onNodeWithText(
                fixture.l10n[
                        L10NKey
                            .menuHistoryPurposeDescription],
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "menu.settingsAI",
            )
            .performClick()
        compose.runOnIdle {
            assertNull(
                fixture.subscription.status,
            )
            assertEquals(
                ScreenType.settingsAI,
                fixture.router.state.value.currentScreenEntry.route
                    .type,
            )
            gate.complete(
                12,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value.reportsCount == 12
        }
        compose
            .onNodeWithText(
                fixture.l10n.text(
                    L10NKey.menuHistoryDescription,
                    mapOf(
                        L10NParameter.count to "12",
                    ),
                ),
            )
            .assertIsDisplayed()
        compose.runOnIdle { model.onDisappear() }
    }

    @Test
    fun optionalFailureKeepsPriorCountAndCancelledReadCannotReplaceIt() {
        var fetch: suspend () -> Int = { 4 }
        var reads = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeReportRepository = {
                    MenuReportRepositoryDouble(
                        it,
                    ) {
                        reads++
                        fetch()
                    }
                },
            )
        val model =
            MenuViewModel(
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
        render(
            model,
        )
        compose.waitUntil(
            5000,
        ) {
            model.state.value.reportsCount == 4
        }
        compose.runOnIdle {
            model.onDisappear()
            fetch = { throw IOException() }
            model.onAppear()
        }
        compose.waitUntil(
            5000,
        ) {
            reads == 2
        }
        compose.runOnIdle {
            assertEquals(
                4,
                model.state.value.reportsCount,
            )
            assertNull(
                fixture.messager.message.value,
            )
        }
        val gate = CompletableDeferred<Int>()
        compose.runOnIdle {
            model.onDisappear()
            fetch = {
                withContext(
                    NonCancellable,
                ) {
                    gate.await()
                }
            }
            model.onAppear()
        }
        compose.waitUntil(
            5000,
        ) {
            reads == 3
        }
        compose.runOnIdle {
            model.onTapBack()
            model.onDisappear()
            gate.complete(
                99,
            )
        }
        compose.waitForIdle()
        compose.runOnIdle {
            assertEquals(
                4,
                model.state.value.reportsCount,
            )
            fetch = { 0 }
            model.onAppear()
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value.reportsCount == 0
        }
        compose
            .onNodeWithText(
                fixture.l10n[
                        L10NKey.menuHistoryEmptyDescription],
            )
            .assertIsDisplayed()
        compose.runOnIdle { model.onDisappear() }
    }

    @Test
    fun menuRoutesAndLegalArgumentsMatchTheirDestinations() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val model =
            MenuViewModel(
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
        compose.runOnIdle {
            listOf(
                    model::onTapHistory to
                        ScreenType.history,
                    model::onTapTemplates to
                        ScreenType.templateList,
                    model::onTapWorkSettings to
                        ScreenType.workSettings,
                    model::onTapSettingsAI to
                        ScreenType.settingsAI,
                    model::onTapSubscription to
                        ScreenType.subscriptionManage,
                    model::onTapStorage to ScreenType.storage,
                )
                .forEach { (action, route) ->
                    action()
                    assertEquals(
                        route,
                        fixture.router.state.value.currentScreenEntry.route
                            .type,
                    )
                    fixture.router.pop()
                }
            model.onTapPrivacyPolicy()
            var args =
                fixture.router.state.value.sheetEntry!!.route.arguments as WebDocumentArguments
            assertEquals(
                fixture.container.applicationConfig.legal
                    .privacyPolicyUrl,
                args.url,
            )
            assertEquals(
                fixture.l10n[L10NKey.privacyPolicyTitle],
                args.title,
            )
            fixture.router.dismissSheet()
            model.onTapTermsAndConditions()
            args = fixture.router.state.value.sheetEntry!!.route.arguments as WebDocumentArguments
            assertEquals(
                fixture.container.applicationConfig.legal
                    .termsAndConditionsUrl,
                args.url,
            )
            assertEquals(
                fixture.l10n[
                        L10NKey.termsAndConditionsTitle],
                args.title,
            )
            fixture.router.dismissSheet()
            model.onTapAboutApp()
            assertEquals(
                SheetType.about,
                fixture.router.state.value.sheetEntry!!
                    .route
                    .type,
            )
        }
    }

    @Test
    fun aboutContactLinksOnlyTheConfiguredEmailAndOpensTheExactMailtoUri() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val opened = mutableListOf<String>()
        val model =
            AboutViewModel(
                openURL = opened::add,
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
        lateinit var text: AnnotatedString
        compose.setContent {
            DThemeWrapperModifier {
                text =
                    model.contactAttributedText(
                        DTheme.current,
                    )
                AboutBottomSheetView(
                    model,
                )
            }
        }
        compose
            .onNodeWithText(
                model.versionDescription,
            )
            .assertIsDisplayed()
        val range =
            text
                .getLinkAnnotations(
                    0,
                    text.length,
                )
                .single()
        assertEquals(
            fixture.container.applicationConfig.contactEmail,
            text.substring(
                range.start,
                range.end,
            ),
        )
        val layouts = mutableListOf<TextLayoutResult>()
        compose
            .onNodeWithTag(
                "about.contact",
            )
            .performSemanticsAction(
                SemanticsActions.GetTextLayoutResult,
            ) {
                it(
                    layouts,
                )
            }
        val position =
            layouts
                .single()
                .getBoundingBox(
                    range.start,
                )
                .center
        compose
            .onNodeWithTag(
                "about.contact",
            )
            .performTouchInput {
                click(
                    position,
                )
            }
        compose.runOnIdle {
            assertEquals(
                listOf(
                    "mailto:" +
                        fixture.container.applicationConfig
                            .contactEmail,
                ),
                opened,
            )
        }
    }

    private fun render(
        model: MenuViewModel,
    ) {
        compose.setContent {
            DThemeWrapperModifier {
                DisposableEffect(
                    model,
                ) {
                    model.onAppear()
                    onDispose { model.onDisappear() }
                }
                MenuScreenView(
                    model,
                )
            }
        }
    }
}
