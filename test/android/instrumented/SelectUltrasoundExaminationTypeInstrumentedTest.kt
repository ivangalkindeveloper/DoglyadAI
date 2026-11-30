package com.medical.doglyad.ai.tests

import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.lifecycle.ViewModelStore
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.router.SheetType
import com.medical.doglyad.ai.domain.UltrasoundExaminationType
import com.medical.doglyad.ai.module.selectultrasoundexaminationtype.*
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import io.ivangalkindeveloper.router.RouteSheet
import java.io.IOException
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class SelectUltrasoundExaminationTypeInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun optionalHistoryFailureKeepsTheEntireCatalogSelectableWithoutAnError() {
        val gate = CompletableDeferred<Unit>()
        var isReadFinished = false
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeReportRepository = { repository ->
                    RecentTypesReportRepositoryDouble(
                        repository,
                        readRecent = {
                            gate.await()
                            isReadFinished = true
                            throw IOException(
                                "optional",
                            )
                        },
                        recordRecent = {},
                    )
                },
            )
        var selected: UltrasoundExaminationType? = null
        val type =
            fixture.container.ultrasoundExaminationTypeGroups.first().examinationTypes.first()
        val model =
            SelectUltrasoundExaminationTypeViewModel(
                arguments =
                    SelectUltrasoundExaminationTypeArguments() {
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
        render(
            model,
        )
        compose
            .onNodeWithTag(
                "examinationType.${type.id}",
            )
            .assertIsEnabled()
        compose.runOnIdle {
            gate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            isReadFinished
        }
        compose.runOnIdle {
            assertEquals(
                fixture.container.ultrasoundExaminationTypeGroups
                    .size,
                model.sections.size,
            )
            assertNull(
                fixture.messager.message.value,
            )
        }
        compose
            .onNodeWithTag(
                "examinationType.${type.id}",
            )
            .performClick()
        compose.waitUntil(
            5000,
        ) {
            selected == type
        }
    }

    @Test
    fun recentAndConfiguredRowsHaveSeparateIdentitiesAndRetainTheCurrentSelection() {
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeReportRepository = { repository ->
                    RecentTypesReportRepositoryDouble(
                        repository,
                        readRecent = {
                            listOf(
                                "missing",
                                fixtureTypeId(
                                    repository,
                                ),
                            )
                        },
                        recordRecent = {},
                    )
                },
            )
        val type =
            fixture.container.ultrasoundExaminationTypeGroups.first().examinationTypes.first()
        runBlocking {
            fixture.container.ultrasoundReportRepository
                .setSelectedExaminationTypeId(
                    type.id,
                )
        }
        val model =
            SelectUltrasoundExaminationTypeViewModel(
                arguments =
                    SelectUltrasoundExaminationTypeArguments(
                        type,
                    ) {},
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
        render(
            model,
        )
        compose.waitUntil(
            5000,
        ) {
            model.sections.first().id == "recent"
        }
        compose.runOnIdle {
            assertEquals(
                listOf(
                    type,
                ),
                model.sections.first().items.map { it.type },
            )
            val ids = model.sections.flatMap { it.items }.map { it.id }
            assertEquals(
                ids.size,
                ids.toSet().size,
            )
            assertTrue(
                model.isSelected(
                    type,
                ),
            )
            assertNull(
                fixture.messager.message.value,
            )
        }
    }

    @Test
    fun requiredSelectionRetriesWithoutDismissalAndOptionalWriteCanOutliveTheSheet() {
        val recordGate = CompletableDeferred<Unit>()
        val recordStarted = CompletableDeferred<Unit>()
        var isRecorded = false
        var attempts = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeReportRepository = { repository ->
                    RecentTypesReportRepositoryDouble(
                        repository,
                        readRecent = { emptyList() },
                        recordRecent = {
                            recordStarted.complete(
                                Unit,
                            )
                            recordGate.await()
                            isRecorded = true
                        },
                    )
                },
            )
        val type =
            fixture.container.ultrasoundExaminationTypeGroups.first().examinationTypes.first()
        val gate = CompletableDeferred<Unit>()
        val model =
            SelectUltrasoundExaminationTypeViewModel(
                arguments =
                    SelectUltrasoundExaminationTypeArguments() {
                        attempts++
                        if (attempts == 1) {
                            gate.await()
                            throw IOException(
                                "required",
                            )
                        }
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
        val store =
            ViewModelStore().apply {
                put(
                    "selection",
                    model,
                )
            }
        render(
            model,
        )
        compose.runOnIdle {
            fixture.router.push(
                RouteSheet(
                    SheetType.selectUltrasoundExaminationType,
                ),
            )
            model.onTypeTap(
                type,
            )
            model.onTypeTap(
                type,
            )
        }
        compose
            .onNodeWithTag(
                "examinationType.${type.id}",
            )
            .assertIsEnabled()
        compose.runOnIdle {
            gate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            fixture.messager.message.value != null
        }
        compose.runOnIdle {
            assertEquals(
                1,
                attempts,
            )
            assertNull(
                model.state.value.currentValue,
            )
            assertEquals(
                SheetType.selectUltrasoundExaminationType,
                fixture.router.state.value.sheetEntry
                    ?.route
                    ?.type,
            )
            assertFalse(
                recordStarted.isCompleted,
            )
            model.onTypeTap(
                type,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            recordStarted.isCompleted && fixture.router.state.value.sheetEntry == null
        }
        compose.runOnIdle {
            assertEquals(
                type,
                model.state.value.currentValue,
            )
            model.onDisappear()
            store.clear()
            recordGate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            isRecorded
        }
        assertEquals(
            2,
            attempts,
        )
    }

    @Test
    fun lateCancelledSelectionCannotCloseTheNextSheetOrRecordHistory() {
        val started = CompletableDeferred<Unit>()
        val gate = CompletableDeferred<Unit>()
        val finished = CompletableDeferred<Unit>()
        var records = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeReportRepository = { repository ->
                    RecentTypesReportRepositoryDouble(
                        repository,
                        readRecent = { emptyList() },
                        recordRecent = { records++ },
                    )
                },
            )
        val type =
            fixture.container.ultrasoundExaminationTypeGroups.first().examinationTypes.first()
        val model =
            SelectUltrasoundExaminationTypeViewModel(
                arguments =
                    SelectUltrasoundExaminationTypeArguments() {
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
        render(
            model,
        )
        compose.runOnIdle {
            model.onTypeTap(
                type,
            )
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
                RouteSheet(
                    SheetType.about,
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
            assertNull(
                model.state.value.currentValue,
            )
            assertEquals(
                0,
                records,
            )
            assertEquals(
                SheetType.about,
                fixture.router.state.value.sheetEntry
                    ?.route
                    ?.type,
            )
            assertNull(
                fixture.messager.message.value,
            )
        }
    }

    private suspend fun fixtureTypeId(
        repository:
            com.medical.doglyad.ai.repository.UltrasoundReportRepositoryInterface,
    ): String =
        requireNotNull(
            repository.getSelectedExaminationTypeId(),
        )

    private fun render(
        model: SelectUltrasoundExaminationTypeViewModel,
    ) {
        compose.setContent {
            DisposableEffect(
                model,
            ) {
                model.onAppear()
                onDispose { model.onDisappear() }
            }
            DThemeWrapperModifier {
                SelectUltrasoundExaminationTypeBottomSheetView(
                    model,
                )
            }
        }
    }
}
