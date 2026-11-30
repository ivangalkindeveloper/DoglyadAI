package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.readymadetemplatelist.*
import com.medical.doglyad.ai.module.templateadd.*
import com.medical.doglyad.ai.module.templatedelete.*
import com.medical.doglyad.ai.module.templateedit.*
import com.medical.doglyad.ai.module.templatelist.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory
import io.ivangalkindeveloper.router.*
import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class TemplateModuleInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun addValidatesFocusAndKeepsEditsMadeDuringOneCapturedSave() {
        val gate = CompletableDeferred<Unit>()
        val saved = mutableListOf<UltrasoundExaminationTemplate>()
        val events = mutableListOf<String>()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeTemplateRepository = {
                    TemplateRepositoryDouble(
                            it,
                        )
                        .apply {
                            save = {
                                saved += it
                                gate.await()
                            }
                        }
                },
            )
        val model =
            TemplateAddViewModel(
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                onSaveTemplate = { template ->
                    fixture.onTemplateSaved(
                        template,
                    ) {
                        events += "changed"
                    }
                    kotlinx.coroutines.currentCoroutineContext().ensureActive()
                    events += "added"
                },
            )
        compose.setContent {
            DThemeWrapperModifier {
                TemplateAddScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            fixture.router.push(
                RouteScreen(
                    ScreenType.templateAdd,
                ),
            )
            model.onTapSave()
            assertEquals(
                TemplateAddFocus.name,
                model.focus,
            )
            model.nameTextController.setText(
                "Named template",
            )
            model.onTapSave()
            assertEquals(
                TemplateAddFocus.content,
                model.focus,
            )
            model.templateTextController.setText(
                "First content",
            )
            model.onTapSave()
            model.onTapSave()
        }
        compose.waitUntil(
            5000,
        ) {
            saved.size == 1
        }
        compose
            .onNodeWithTag(
                "template.save",
            )
            .assertIsEnabled()
        compose.runOnIdle {
            model.templateTextController.setText(
                "Later edit",
            )
            gate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            events.size == 2
        }
        compose.runOnIdle {
            assertEquals(
                listOf(
                    "changed",
                    "added",
                ),
                events,
            )
            assertEquals(
                ScreenType.templateAdd,
                fixture.router.state.value.currentScreenEntry.route
                    .type,
            )
            assertEquals(
                "First content",
                saved.single().content,
            )
            assertEquals(
                "Later edit",
                model.templateTextController.text,
            )
            model.onTapSave()
        }
        compose.waitUntil(
            5000,
        ) {
            saved.size == 2 &&
                fixture.router.state.value.currentScreenEntry.route.type == ScreenType.scan
        }
        compose.runOnIdle {
            assertEquals(
                saved[0].id,
                saved[1].id,
            )
            model.onDisappear()
        }
    }

    @Test
    fun addFailureKeepsFieldsAndReadyMadeSelectionUsesTheSameControllers() {
        var writes = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeTemplateRepository = {
                    TemplateRepositoryDouble(
                            it,
                        )
                        .apply {
                            save = {
                                writes++
                                throw IOException(
                                    "Disk",
                                )
                            }
                        }
                },
            )
        val model =
            TemplateAddViewModel(
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                onSaveTemplate = { template ->
                    fixture.onTemplateSaved(
                        template,
                    ) {}
                },
            )
        val preview =
            ModulePreviewFactory(
                context,
            )
        compose.setContent {
            DThemeWrapperModifier {
                TemplateAddScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            fixture.router.push(
                RouteScreen(
                    ScreenType.templateAdd,
                ),
            )
            model.onTapReadyMadeTemplates()
            val args =
                fixture.router.state.value.currentScreenEntry.route.arguments
                    as ReadyMadeTemplateListArguments
            fixture.router.pop()
            args.onTemplateSelected(
                preview.readyMadeTemplates.first(),
            )
            assertEquals(
                preview.readyMadeTemplates.first().title,
                model.nameTextController.text,
            )
            model.onTapSave()
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is TemplateAddErrorState
        }
        compose.runOnIdle {
            assertEquals(
                1,
                writes,
            )
            assertEquals(
                preview.readyMadeTemplates.first().content,
                model.templateTextController.text,
            )
            assertNotNull(
                fixture.messager.message.value,
            )
            model.onTapSave()
        }
        compose.waitUntil(
            5000,
        ) {
            writes == 2
        }
        compose.runOnIdle { model.onDisappear() }
    }

    @Test
    fun cancelledAddCannotCloseANewScreenOrInvokeSuccess() {
        val gate = CompletableDeferred<Unit>()
        val started = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        var callbacks = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeTemplateRepository = {
                    TemplateRepositoryDouble(
                            it,
                        )
                        .apply {
                            save = {
                                started.complete(
                                    Unit,
                                )
                                withContext(
                                    NonCancellable,
                                ) {
                                    gate.await()
                                }
                                finished.complete(
                                    Unit,
                                )
                            }
                        }
                },
            )
        val model =
            TemplateAddViewModel(
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                onSaveTemplate = { template ->
                    fixture.onTemplateSaved(
                        template,
                    ) {}

                    kotlinx.coroutines.currentCoroutineContext().ensureActive()
                    callbacks++
                },
            )
        compose.setContent {
            DThemeWrapperModifier {
                TemplateAddScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            fixture.router.push(
                RouteScreen(
                    ScreenType.templateAdd,
                ),
            )
            model.nameTextController.setText(
                "Name",
            )
            model.templateTextController.setText(
                "Content",
            )
            model.onTapSave()
        }
        compose.waitUntil(
            5000,
        ) {
            started.isCompleted
        }
        compose.runOnIdle {
            model.onTapBack()
            model.onDisappear()
            fixture.router.push(
                RouteScreen(
                    ScreenType.menu,
                ),
            )
            gate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            finished.isCompleted
        }
        compose.runOnIdle {
            assertEquals(
                ScreenType.menu,
                fixture.router.state.value.currentScreenEntry.route
                    .type,
            )
            assertEquals(
                0,
                callbacks,
            )
            assertNull(
                fixture.messager.message.value,
            )
        }
    }

    @Test
    fun editRestoresUntouchedFieldsButKeepsTextTypedThenCleared() {
        val gate = CompletableDeferred<Unit>()
        var reads = 0
        val template =
            ModulePreviewFactory(
                    context,
                )
                .template
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeTemplateRepository = {
                    TemplateRepositoryDouble(
                            it,
                        )
                        .apply {
                            read = { _, _ ->
                                reads++
                                gate.await()
                                template
                            }
                        }
                },
            )
        val model =
            TemplateEditViewModel(
                arguments =
                    TemplateEditArguments(
                        template.id,
                    ),
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                onSaveTemplate = { template ->
                    fixture.onTemplateSaved(
                        template,
                    ) {}
                },
                onDeleteTemplate = { id ->
                    fixture.onTemplateDeleted(
                        id,
                    ) {}
                },
            )
        compose.setContent {
            DThemeWrapperModifier {
                TemplateEditScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle { model.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            reads == 1
        }
        compose
            .onNodeWithTag(
                "template.save",
            )
            .assertIsEnabled()
        compose.runOnIdle {
            model.nameTextController.setText(
                "Typed",
            )
            model.nameTextController.setText(
                "",
            )
            model.onTapSave()
            gate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.templateTextController.text == template.content
        }
        compose.runOnIdle {
            assertEquals(
                "",
                model.nameTextController.text,
            )
            assertTrue(
                model.state.value is TemplateEditInitialState,
            )
            model.onDisappear()
            model.onAppear()
            assertEquals(
                1,
                reads,
            )
            model.onDisappear()
        }
    }

    @Test
    fun editFailedReadCanRetryWithoutLosingEditsAndMissingRecordIsAnError() {
        var reads = 0
        val template =
            ModulePreviewFactory(
                    context,
                )
                .template
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeTemplateRepository = {
                    TemplateRepositoryDouble(
                            it,
                        )
                        .apply {
                            read = { _, _ ->
                                reads++
                                if (reads == 1) null else template
                            }
                        }
                },
            )
        val model =
            TemplateEditViewModel(
                arguments =
                    TemplateEditArguments(
                        template.id,
                    ),
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                onSaveTemplate = { template ->
                    fixture.onTemplateSaved(
                        template,
                    ) {}
                },
                onDeleteTemplate = { id ->
                    fixture.onTemplateDeleted(
                        id,
                    ) {}
                },
            )
        compose.setContent {
            DThemeWrapperModifier {
                TemplateEditScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle { model.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is TemplateEditInitializationErrorState
        }
        compose
            .onNodeWithTag(
                "template.delete",
            )
            .assertIsNotEnabled()
        compose.runOnIdle {
            model.nameTextController.setText(
                "Typed",
            )
            model.nameTextController.setText(
                "",
            )
            model.onTapSave()
            assertTrue(
                fixture.savedTemplates().isEmpty(),
            )
            model.onTapRetryInitialization()
        }
        compose.waitUntil(
            5000,
        ) {
            reads == 2 && model.templateTextController.text == template.content
        }
        compose.runOnIdle {
            assertEquals(
                "",
                model.nameTextController.text,
            )
            assertTrue(
                model.state.value is TemplateEditInitialState,
            )
            model.onDisappear()
        }
    }

    @Test
    fun cancelledEditReadDoesNotReplaceAReopenedRead() {
        val old = CompletableDeferred<Unit>()
        val fresh = CompletableDeferred<Unit>()
        var reads = 0
        var finished = 0
        val template =
            ModulePreviewFactory(
                    context,
                )
                .template
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeTemplateRepository = {
                    TemplateRepositoryDouble(
                            it,
                        )
                        .apply {
                            read = { _, _ ->
                                val count = ++reads
                                withContext(
                                    NonCancellable,
                                ) {
                                    if (count == 1) old.await() else fresh.await()
                                }
                                finished++
                                template.copy(
                                    name = "Read $count",
                                )
                            }
                        }
                },
            )
        val model =
            TemplateEditViewModel(
                arguments =
                    TemplateEditArguments(
                        template.id,
                    ),
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                onSaveTemplate = { template ->
                    fixture.onTemplateSaved(
                        template,
                    ) {}
                },
                onDeleteTemplate = { id ->
                    fixture.onTemplateDeleted(
                        id,
                    ) {}
                },
            )
        compose.setContent {
            DThemeWrapperModifier {
                TemplateEditScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle { model.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            reads == 1
        }
        compose.runOnIdle {
            model.onDisappear()
            model.onAppear()
        }
        compose.waitUntil(
            5000,
        ) {
            reads == 2
        }
        compose.runOnIdle {
            old.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            finished == 1
        }
        compose.runOnIdle {
            assertEquals(
                "",
                model.nameTextController.text,
            )
            fresh.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.nameTextController.text == "Read 2"
        }
        compose.runOnIdle { model.onDisappear() }
    }

    @Test
    fun editDeletionConfirmsBeforeTheWriteAndRetainsTheFormOnFailure() {
        val template =
            ModulePreviewFactory(
                    context,
                )
                .template
        var deletes = 0
        var changes = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeTemplateRepository = {
                    TemplateRepositoryDouble(
                            it,
                        )
                        .apply {
                            read = { _, _ -> template }
                            delete = {
                                assertEquals(
                                    template.id,
                                    it,
                                )
                                deletes++
                                if (deletes == 1)
                                    throw IOException(
                                        "Disk",
                                    )
                            }
                        }
                },
            )
        val model =
            TemplateEditViewModel(
                arguments =
                    TemplateEditArguments(
                        template.id,
                    ) {
                        changes++
                    },
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                onSaveTemplate = { template ->
                    fixture.onTemplateSaved(
                        template,
                    ) {
                        changes++
                    }
                },
                onDeleteTemplate = { id ->
                    fixture.onTemplateDeleted(
                        id,
                    ) {
                        changes++
                    }
                },
            )
        compose.setContent {
            DThemeWrapperModifier {
                TemplateEditScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            fixture.router.push(
                RouteScreen(
                    ScreenType.templateEdit,
                ),
            )
            model.onAppear()
        }
        compose.waitUntil(
            5000,
        ) {
            model.nameTextController.text == template.name
        }
        compose.runOnIdle {
            model.onTapDelete()
            assertEquals(
                0,
                deletes,
            )
            val args = fixture.router.sheet!!.arguments as TemplateDeleteArguments
            TemplateDeleteViewModel(
                    arguments = args,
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
                .onTapConfirm()
            assertNull(
                fixture.router.sheet,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is TemplateEditErrorState
        }
        compose.runOnIdle {
            assertEquals(
                template.content,
                model.templateTextController.text,
            )
            assertEquals(
                0,
                changes,
            )
            model.onTapDelete()
            val args = fixture.router.sheet!!.arguments as TemplateDeleteArguments
            TemplateDeleteViewModel(
                    arguments = args,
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
                .onTapConfirm()
        }
        compose.waitUntil(
            5000,
        ) {
            fixture.router.state.value.currentScreenEntry.route.type == ScreenType.scan
        }
        compose.runOnIdle {
            assertEquals(
                2,
                deletes,
            )
            assertEquals(
                1,
                changes,
            )
            model.onDisappear()
        }
    }

    @Test
    fun localListShowsEmptyContentAndKeepsItsLoadedTemplatesOnFailure() {
        val template =
            ModulePreviewFactory(
                    context,
                )
                .template
        var reads = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeTemplateRepository = {
                    TemplateRepositoryDouble(
                            it,
                        )
                        .apply {
                            list = {
                                when (++reads) {
                                    1 -> emptyList()
                                    2 ->
                                        listOf(
                                            template,
                                        )
                                    else ->
                                        throw IOException(
                                            "Disk",
                                        )
                                }
                            }
                        }
                },
            )
        val model =
            TemplateListViewModel(
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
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
        compose.setContent {
            DThemeWrapperModifier {
                TemplateListScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle { model.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is TemplateListEmptyState
        }
        compose
            .onNodeWithTag(
                "templateList.action",
            )
            .assertIsEnabled()
        compose.runOnIdle { model.onTapRetry() }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is TemplateListContentState
        }
        compose.runOnIdle { model.onTapRetry() }
        compose.waitUntil(
            5000,
        ) {
            reads == 3 && fixture.messager.message.value != null
        }
        compose.runOnIdle {
            assertEquals(
                listOf(
                    template,
                ),
                (model.state.value as TemplateListContentState)
                    .templates,
            )
            model.onTapTemplate(
                template,
            )
            assertEquals(
                template.id,
                (fixture.router.state.value.currentScreenEntry.route.arguments
                        as TemplateEditArguments)
                    .templateId,
            )
            model.onDisappear()
        }
    }

    @Test
    fun anEmptyRemoteCatalogReturnsToTheUnsavedTemplate() {
        val loaded = CompletableDeferred<Unit>()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeTemplateRepository = {
                    TemplateRepositoryDouble(
                            it,
                        )
                        .apply {
                            readyMade = {
                                loaded.complete(
                                    Unit,
                                )
                                emptyList()
                            }
                        }
                },
            )
        compose.runOnUiThread {
            fixture.router.push(
                RouteScreen(
                    ScreenType.templateAdd,
                    TemplateAddArguments(),
                ),
            )
        }
        var rootView: android.view.View? = null
        compose.setContent {
            rootView = androidx.compose.ui.platform.LocalView.current
            RegressionNavigation(
                fixture,
            )
        }
        compose
            .onNodeWithTag(
                "template.name",
            )
            .performScrollTo()
            .performClick()
            .performTextReplacement(
                "Retained unsaved template",
            )
        val view =
            checkNotNull(
                rootView,
            )
        compose.waitUntil(
            15000,
        ) {
            androidx.core.view.ViewCompat
                .getRootWindowInsets(
                    view,
                )
                ?.isVisible(
                    androidx.core.view.WindowInsetsCompat.Type
                        .ime(),
                ) == true
        }
        compose
            .onNodeWithTag(
                "template.name",
            )
            .assertIsFocused()
        compose
            .onNodeWithTag(
                "keyboard.done",
            )
            .assertIsDisplayed()
            .performClick()
        compose.waitUntil(
            15000,
        ) {
            androidx.core.view.ViewCompat
                .getRootWindowInsets(
                    view,
                )
                ?.isVisible(
                    androidx.core.view.WindowInsetsCompat.Type
                        .ime(),
                ) == false
        }
        compose
            .onNodeWithTag(
                "template.name",
            )
            .assertIsNotFocused()
        compose
            .onNodeWithTag(
                "template.readyMade",
            )
            .performScrollTo()
            .assertIsDisplayed()
            .performClick()
        compose.waitUntil(
            10000,
        ) {
            fixture.router.state.value.currentScreenEntry.route.type ==
                ScreenType.readyMadeTemplateList && loaded.isCompleted
        }
        val empty = fixture.l10n[L10NKey.readyMadeTemplateListEmptyDescription]
        compose.waitUntil(
            10000,
        ) {
            compose
                .onAllNodesWithText(
                    empty,
                )
                .fetchSemanticsNodes()
                .isNotEmpty()
        }
        compose
            .onNodeWithText(
                empty,
            )
            .assertIsDisplayed()
        compose
            .onNodeWithText(
                fixture.l10n[
                        L10NKey
                            .readyMadeTemplateListErrorDescription],
            )
            .assertDoesNotExist()
        RegressionCapture.save(
            compose,
            "ReadyMadeTemplateList-empty-catalog",
        )
        compose
            .onNodeWithTag(
                "navigation.back",
            )
            .performClick()
        compose
            .onNodeWithTag(
                "template.name",
            )
            .performScrollTo()
            .assertTextContains(
                "Retained unsaved template",
            )
        assertTrue(
            fixture.savedTemplates().isEmpty(),
        )
    }

    @Test
    fun readyMadeRetryFiltersByLocalizedTypeAndReturnsSelectionAfterPop() {
        val templates =
            ModulePreviewFactory(
                    context,
                )
                .readyMadeTemplates
        var requests = 0
        var selected: UltrasoundExaminationReadyMadeTemplate? = null
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeTemplateRepository = {
                    TemplateRepositoryDouble(
                            it,
                        )
                        .apply {
                            readyMade = {
                                requests++
                                if (requests == 1)
                                    throw IOException(
                                        "Offline",
                                    )
                                templates
                            }
                        }
                },
            )
        val model =
            ReadyMadeTemplateListViewModel(
                arguments =
                    ReadyMadeTemplateListArguments() {
                        assertEquals(
                            ScreenType.scan,
                            fixture.router.state.value.currentScreenEntry.route
                                .type,
                        )
                        selected = it
                    },
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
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
        compose.setContent {
            RegressionScreen(
                fixture,
            ) {
                ReadyMadeTemplateListScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            fixture.router.push(
                RouteScreen(
                    ScreenType.readyMadeTemplateList,
                ),
            )
            model.onAppear()
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is ReadyMadeTemplateListErrorState
        }
        compose
            .onNodeWithTag(
                "readyMade.search",
            )
            .assertDoesNotExist()
        RegressionCapture.save(
            compose,
            "ReadyMadeTemplateList-catalog-failed",
        )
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
        compose
            .onNodeWithTag(
                "readyMade.retry",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            model.state.value is ReadyMadeTemplateListSuccessState
        }
        val thyroid = templates.single { it.examinationType == "thyroidGland" }
        compose
            .onNodeWithText(
                thyroid.title,
            )
            .performScrollTo()
            .assertIsDisplayed()
        RegressionCapture.save(
            compose,
            "ReadyMadeTemplateList-catalog-recovered",
        )
        compose.runOnIdle {
            val typeTitle =
                model.examinationTypeTitle(
                    templates.first(),
                )
            model.searchTextController.setText(
                "  ${typeTitle.uppercase()}  ",
            )
            assertTrue(
                model.filteredTemplates.contains(
                    templates.first(),
                ),
            )
            model.searchTextController.setText(
                "No matching template 000",
            )
            assertTrue(
                model.filteredTemplates.isEmpty(),
            )
            model.searchTextController.setText(
                " ",
            )
            assertEquals(
                templates,
                model.filteredTemplates,
            )
            model.onTapTemplate(
                templates.first(),
            )
            assertEquals(
                templates.first(),
                selected,
            )
            model.onDisappear()
        }
    }

    @Test
    fun readyMadeCancelsLateResultsAndResumesTheCancelledLoad() {
        var requests = 0
        var completions = 0
        val gate = CompletableDeferred<Unit>()
        val templates =
            ModulePreviewFactory(
                    context,
                )
                .readyMadeTemplates
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeTemplateRepository = {
                    TemplateRepositoryDouble(
                            it,
                        )
                        .apply {
                            readyMade = {
                                val count = ++requests
                                if (count == 1)
                                    withContext(
                                        NonCancellable,
                                    ) {
                                        gate.await()
                                    }
                                completions++
                                if (count == 1) emptyList() else templates
                            }
                        }
                },
            )
        val model =
            ReadyMadeTemplateListViewModel(
                arguments =
                    ReadyMadeTemplateListArguments() {},
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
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
        compose.setContent {
            RegressionScreen(
                fixture,
            ) {
                ReadyMadeTemplateListScreenView(
                    model,
                )
            }
        }
        compose.runOnIdle { model.onAppear() }
        compose.waitUntil(
            5000,
        ) {
            requests == 1
        }
        compose.runOnIdle {
            model.onDisappear()
            model.onAppear()
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is ReadyMadeTemplateListSuccessState
        }
        compose.runOnIdle {
            gate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            completions == 2
        }
        compose.runOnIdle {
            assertEquals(
                templates,
                model.filteredTemplates,
            )
            assertNull(
                fixture.messager.message.value,
            )
            model.onDisappear()
        }
    }
}
