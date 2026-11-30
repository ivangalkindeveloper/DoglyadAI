package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.ScreenType
import com.medical.doglyad.ai.domain.UltrasoundExaminationTemplate
import com.medical.doglyad.ai.module.templateadd.*
import com.medical.doglyad.ai.module.templateedit.*
import com.medical.doglyad.ai.module.templatelist.*
import com.medical.doglyad.ai.repository.TemplateRepositoryInterface
import io.ivangalkindeveloper.router.RouteScreen
import java.io.IOException
import java.util.UUID
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class TemplateRecoveryInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val name = "Retry template"
    private val content = "Retained description and conclusion"
    private val changed = "Changed after retry"

    @Test
    fun failedCreationKeepsBothFieldsAndOneRetryAddsExactlyOneTemplate() {
        var attempts = 0
        val fixture = fixture { delegate ->
            TemplateRepositoryDouble(
                    delegate,
                )
                .apply {
                    save = { template ->
                        if (++attempts == 1)
                            throw IOException(
                                "Test write failure",
                            )
                        delegate.saveTemplate(
                            template,
                        )
                    }
                }
        }
        list(
            fixture,
        )
        compose
            .onNodeWithTag(
                "templateList.action",
            )
            .performClick()
        compose
            .onNodeWithTag(
                "template.name",
            )
            .performScrollTo()
            .performTextReplacement(
                name,
            )
        compose
            .onNodeWithTag(
                "template.content",
            )
            .performScrollTo()
            .performTextReplacement(
                content,
            )
        compose
            .onNodeWithTag(
                "template.save",
            )
            .performClick()
        awaitMessage()
        compose
            .onNodeWithTag(
                "template.name",
            )
            .assertTextContains(
                name,
            )
        compose
            .onNodeWithTag(
                "template.content",
            )
            .assertTextContains(
                content,
            )
        assertTrue(
            fixture.savedTemplates().isEmpty(),
        )
        RegressionCapture.save(
            compose,
            "TemplateAdd-save-failed",
        )
        dismissError()
        compose
            .onNodeWithTag(
                "template.save",
            )
            .performClick()
        awaitList()
        awaitText(
            name,
        )
        compose
            .onAllNodesWithText(
                name,
            )
            .assertCountEquals(
                1,
            )
        assertEquals(
            content,
            fixture.savedTemplates().single().content,
        )
        assertEquals(
            2,
            attempts,
        )
        RegressionCapture.save(
            compose,
            "TemplateList-retry-saved",
        )
        compose
            .onNodeWithText(
                name,
            )
            .performClick()
        awaitText(
            content,
        )
        compose
            .onNodeWithTag(
                "template.content",
            )
            .assertTextContains(
                content,
            )
    }

    @Test
    fun listReadFailureShowsAnErrorAndRetryRestoresTheStoredTemplate() {
        var reads = 0
        val fixture = fixture { delegate ->
            TemplateRepositoryDouble(
                    delegate,
                )
                .apply {
                    list = { types ->
                        if (++reads == 1)
                            throw IOException(
                                "Test read failure",
                            )
                        delegate.getTemplates(
                            types,
                        )
                    }
                }
        }
        seed(
            fixture,
        )
        list(
            fixture,
        )
        awaitMessage()
        compose
            .onNodeWithTag(
                "templateList.action",
            )
            .assertTextContains(
                fixture.l10n[L10NKey.buttonUpdate],
            )
        compose
            .onNodeWithText(
                name,
            )
            .assertDoesNotExist()
        RegressionCapture.save(
            compose,
            "TemplateList-load-failed",
        )
        dismissError()
        compose
            .onNodeWithTag(
                "templateList.action",
            )
            .performClick()
        awaitText(
            name,
        )
        compose
            .onNodeWithText(
                name,
            )
            .assertIsDisplayed()
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertDoesNotExist()
        assertEquals(
            2,
            reads,
        )
        RegressionCapture.save(
            compose,
            "TemplateList-load-retried",
        )
    }

    @Test
    fun failedEditReadAndWriteRecoverWithoutReplacingOrDuplicatingTheTemplate() {
        var reads = 0
        var isEditWriteArmed = false
        val fixture = fixture { delegate ->
            TemplateRepositoryDouble(
                    delegate,
                )
                .apply {
                    read = { id, types ->
                        if (++reads == 1)
                            throw IOException(
                                "Test read failure",
                            )
                        delegate.getTemplate(
                            id,
                            types,
                        )
                    }
                    save = { template ->
                        if (isEditWriteArmed) {
                            isEditWriteArmed = false
                            throw IOException(
                                "Test write failure",
                            )
                        }
                        delegate.saveTemplate(
                            template,
                        )
                    }
                }
        }
        val original =
            seed(
                fixture,
            )
        list(
            fixture,
        )
        awaitText(
            name,
        )
        compose
            .onNodeWithText(
                name,
            )
            .performClick()
        awaitMessage()
        compose
            .onNodeWithTag(
                "template.save",
            )
            .assertTextContains(
                fixture.l10n[L10NKey.buttonUpdate],
            )
        compose
            .onNodeWithTag(
                "template.name",
            )
            .assertIsEnabled()
        RegressionCapture.save(
            compose,
            "TemplateEdit-load-failed",
        )
        dismissError()
        compose
            .onNodeWithTag(
                "template.save",
            )
            .performClick()
        awaitText(
            content,
        )
        compose
            .onNodeWithTag(
                "template.name",
            )
            .assertTextContains(
                name,
            )
        compose.runOnIdle { isEditWriteArmed = true }
        compose
            .onNodeWithTag(
                "template.content",
            )
            .performTextReplacement(
                changed,
            )
        compose
            .onNodeWithTag(
                "template.save",
            )
            .performClick()
        awaitMessage()
        compose
            .onNodeWithTag(
                "template.content",
            )
            .assertTextContains(
                changed,
            )
        assertEquals(
            original,
            fixture.savedTemplates().single(),
        )
        RegressionCapture.save(
            compose,
            "TemplateEdit-save-failed",
        )
        dismissError()
        compose
            .onNodeWithTag(
                "template.save",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            fixture.router.state.value.currentScreenEntry.route.type == ScreenType.templateList
        }
        awaitList()
        awaitText(
            name,
        )
        compose
            .onAllNodesWithText(
                name,
            )
            .assertCountEquals(
                1,
            )
        compose
            .onNodeWithText(
                name,
            )
            .performClick()
        awaitText(
            changed,
        )
        assertEquals(
            original.copy(
                content = changed,
            ),
            fixture.savedTemplates().single(),
        )
        RegressionCapture.save(
            compose,
            "TemplateEdit-retry-saved",
        )
    }

    private fun fixture(
        decorate:
            (
                TemplateRepositoryInterface
            ) -> TemplateRepositoryInterface,
    ): AndroidTestModuleFactory =
        AndroidTestModuleFactory(
            InstrumentationRegistry.getInstrumentation()
                .context,
            makeTemplateRepository = decorate,
        )

    private fun seed(
        fixture: AndroidTestModuleFactory,
    ): UltrasoundExaminationTemplate {
        val type =
            fixture.container.ultrasoundExaminationTypeGroups
                .flatMap { it.examinationTypes }
                .single { it.id == "thyroidGland" }
        val template =
            UltrasoundExaminationTemplate(
                UUID.randomUUID().toString(),
                type,
                name,
                content,
            )
        runBlocking {
            fixture.container.templateRepository
                .saveTemplate(
                    template,
                )
        }
        return template
    }

    private fun list(
        fixture: AndroidTestModuleFactory,
    ) {
        val router = fixture.router
        val initial = TemplateListArguments()
        runBlocking {
            fixture.container.ultrasoundReportRepository
                .setSelectedExaminationTypeId(
                    "thyroidGland",
                )
        }
        compose.runOnIdle {
            router.push(
                RouteScreen(
                    ScreenType.templateList,
                    initial,
                ),
            )
        }
        compose.setContent {
            val state by router.state.collectAsState()
            val entry = state.currentScreenEntry
            key(
                entry.key,
            ) {
                RegressionScreen(
                    fixture,
                ) {
                    when (val args = entry.route.arguments) {
                        is TemplateListArguments -> {
                            val model = remember {
                                TemplateListViewModel(
                                    container =
                                        fixture.container,
                                    router = fixture.router,
                                    messager =
                                        fixture.messager,
                                    getSettingsAI =
                                        fixture
                                            .getSettingsAI,
                                    getSubscriptionStatus =
                                        fixture
                                            .getSubscriptionStatus,
                                    observeSubscriptionStatus =
                                        fixture
                                            .observeSubscriptionStatus,
                                    onSubscriptionStatusUpdated =
                                        fixture
                                            .onSubscriptionStatusUpdated,
                                    onRefreshSubscriptionStatus =
                                        fixture
                                            .onRefreshSubscriptionStatus,
                                )
                            }
                            DisposableEffect(
                                model,
                            ) {
                                model.onAppear()
                                onDispose { model.onDisappear() }
                            }
                            TemplateListScreenView(
                                model,
                            )
                        }
                        is TemplateAddArguments -> {
                            val model = remember {
                                TemplateAddViewModel(
                                    container =
                                        fixture.container,
                                    router = fixture.router,
                                    messager =
                                        fixture.messager,
                                    getSettingsAI =
                                        fixture
                                            .getSettingsAI,
                                    getSubscriptionStatus =
                                        fixture
                                            .getSubscriptionStatus,
                                    observeSubscriptionStatus =
                                        fixture
                                            .observeSubscriptionStatus,
                                    onSubscriptionStatusUpdated =
                                        fixture
                                            .onSubscriptionStatusUpdated,
                                    onRefreshSubscriptionStatus =
                                        fixture
                                            .onRefreshSubscriptionStatus,
                                    onSaveTemplate = { template ->
                                        fixture
                                            .onTemplateSaved(
                                                template,
                                            ) {
                                                args.onTemplatesChanged?.invoke()
                                            }
                                        kotlinx.coroutines.currentCoroutineContext().ensureActive()
                                        args.onAddSuccess
                                            ?.invoke(
                                                template,
                                            )
                                    },
                                )
                            }
                            DisposableEffect(
                                model,
                            ) {
                                model.onAppear()
                                onDispose { model.onDisappear() }
                            }
                            TemplateAddScreenView(
                                model,
                            )
                        }
                        is TemplateEditArguments -> {
                            val model = remember {
                                TemplateEditViewModel(
                                    arguments = args,
                                    container =
                                        fixture.container,
                                    router = fixture.router,
                                    messager =
                                        fixture.messager,
                                    getSettingsAI =
                                        fixture
                                            .getSettingsAI,
                                    getSubscriptionStatus =
                                        fixture
                                            .getSubscriptionStatus,
                                    observeSubscriptionStatus =
                                        fixture
                                            .observeSubscriptionStatus,
                                    onSubscriptionStatusUpdated =
                                        fixture
                                            .onSubscriptionStatusUpdated,
                                    onRefreshSubscriptionStatus =
                                        fixture
                                            .onRefreshSubscriptionStatus,
                                    onSaveTemplate = { template ->
                                        fixture
                                            .onTemplateSaved(
                                                template,
                                            ) {
                                                args.onTemplatesChanged?.invoke()
                                            }
                                    },
                                    onDeleteTemplate = { id ->
                                        fixture
                                            .onTemplateDeleted(
                                                id,
                                            ) {
                                                args.onTemplatesChanged?.invoke()
                                            }
                                    },
                                )
                            }
                            DisposableEffect(
                                model,
                            ) {
                                model.onAppear()
                                onDispose { model.onDisappear() }
                            }
                            TemplateEditScreenView(
                                model,
                            )
                        }
                    }
                }
            }
        }
    }

    private fun awaitList() {
        compose.waitUntil(
            5000,
        ) {
            compose
                .onAllNodesWithTag(
                    "templateList.screen",
                )
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }

    private fun awaitText(
        value: String,
    ) {
        compose.waitUntil(
            5000,
        ) {
            compose
                .onAllNodesWithText(
                    value,
                )
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
    }

    private fun awaitMessage() {
        compose.waitUntil(
            5000,
        ) {
            compose
                .onAllNodesWithTag(
                    "message.error",
                    useUnmergedTree = true,
                )
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertIsDisplayed()
    }

    private fun dismissError() {
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .performTouchInput { click() }
        compose
            .onNodeWithTag(
                "message.error",
                useUnmergedTree = true,
            )
            .assertDoesNotExist()
    }
}
