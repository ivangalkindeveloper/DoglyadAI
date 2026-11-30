package com.medical.doglyad.ai.tests

import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.manager.PermissionType
import com.medical.doglyad.ai.application.router.SheetType
import com.medical.doglyad.ai.module.importmedia.ImportMediaArguments
import com.medical.doglyad.ai.module.scan.*
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class ScanPermissionInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun denialRoutesToTheMatchingExplanationAndKeepsTheForm() {
        compose.setContent {}
        for (type in PermissionType.entries) {
            var requests = 0
            val fixture =
                AndroidTestModuleFactory(
                    context,
                    permissionManager =
                        PermissionManagerDouble {
                            assertEquals(
                                type,
                                it,
                            )
                            requests++
                            false
                        },
                )
            val model =
                ScanViewModel(
                    context =
                        InstrumentationRegistry.getInstrumentation()
                            .targetContext,
                    container = fixture.container,
                    router = fixture.router,
                    messager = fixture.messager,
                    getSettingsAI = fixture.getSettingsAI,
                    getNeuralModel = fixture.getNeuralModel,
                    onNeuralModelSelected =
                        fixture.onNeuralModelSelected,
                    getSubscriptionStatus =
                        fixture.getSubscriptionStatus,
                    observeSubscriptionStatus =
                        fixture.observeSubscriptionStatus,
                    onSubscriptionStatusUpdated =
                        fixture.onSubscriptionStatusUpdated,
                    onRefreshSubscriptionStatus =
                        fixture.onRefreshSubscriptionStatus,
                    observeExaminationChanges =
                        fixture.observeExaminationChanges,
                    getSelectedTemplate =
                        fixture.getSelectedTemplate,
                    onTemplateSelected =
                        fixture.onTemplateSelected,
                    onStartReportGeneration = { request ->
                        fixture.onStartReportGeneration(
                            request,
                            null,
                        )
                    },
                    onTemplateReset = {
                        fixture.onTemplateSelected(
                            null,
                        )
                    },
                )
            compose.runOnIdle {
                fixture.subscription.update(
                    fixture.subscriptionStatus(),
                )
                model.onAppear()
                model.patientNameTextController.setText(
                    "Preserved",
                )
                invoke(
                    model,
                    fixture,
                    type,
                )
            }
            compose.waitUntil(
                5000,
            ) {
                fixture.router.sheet != null
            }
            compose.runOnIdle {
                assertEquals(
                    1,
                    requests,
                )
                assertEquals(
                    when (type) {
                        PermissionType.camera -> SheetType.permissionCamera
                        PermissionType.microphone -> SheetType.permissionSpeech
                        PermissionType.photoLibrary -> SheetType.permissionPhotoLibrary
                    },
                    fixture.router.sheet?.type,
                )
                assertEquals(
                    "Preserved",
                    model.patientNameTextController.text,
                )
                assertTrue(
                    model.state.value is ScanInitialState,
                )
                model.onDisappear()
            }
        }
    }

    @Test
    fun delayedGrantStartsOneFlowWithoutBlockingOrReplacingFormEdits() {
        compose.setContent {}
        for (type in PermissionType.entries) {
            val grant = CompletableDeferred<Boolean>()
            var requests = 0
            val fixture =
                AndroidTestModuleFactory(
                    context,
                    permissionManager =
                        PermissionManagerDouble {
                            requests++
                            grant.await()
                        },
                )
            val model =
                ScanViewModel(
                    context =
                        InstrumentationRegistry.getInstrumentation()
                            .targetContext,
                    container = fixture.container,
                    router = fixture.router,
                    messager = fixture.messager,
                    getSettingsAI = fixture.getSettingsAI,
                    getNeuralModel = fixture.getNeuralModel,
                    onNeuralModelSelected =
                        fixture.onNeuralModelSelected,
                    getSubscriptionStatus =
                        fixture.getSubscriptionStatus,
                    observeSubscriptionStatus =
                        fixture.observeSubscriptionStatus,
                    onSubscriptionStatusUpdated =
                        fixture.onSubscriptionStatusUpdated,
                    onRefreshSubscriptionStatus =
                        fixture.onRefreshSubscriptionStatus,
                    observeExaminationChanges =
                        fixture.observeExaminationChanges,
                    getSelectedTemplate =
                        fixture.getSelectedTemplate,
                    onTemplateSelected =
                        fixture.onTemplateSelected,
                    onStartReportGeneration = { request ->
                        fixture.onStartReportGeneration(
                            request,
                            null,
                        )
                    },
                    onTemplateReset = {
                        fixture.onTemplateSelected(
                            null,
                        )
                    },
                )
            compose.runOnIdle {
                fixture.subscription.update(
                    fixture.subscriptionStatus(),
                )
                model.onAppear()
                val action =
                    action(
                        model,
                        fixture,
                        type,
                    )
                action()
                action()
                model.patientNameTextController.setText(
                    "While permission is pending",
                )
                assertTrue(
                    model.state.value is ScanInitialState,
                )
                assertNull(
                    fixture.router.sheet,
                )
            }
            compose.waitUntil(
                5000,
            ) {
                requests == 1
            }
            compose.runOnIdle {
                grant.complete(
                    true,
                )
            }
            compose.waitUntil(
                5000,
            ) {
                fixture.router.sheet != null
            }
            compose.runOnIdle {
                assertEquals(
                    when (type) {
                        PermissionType.camera -> SheetType.scanCamera
                        PermissionType.microphone -> SheetType.scanSpeech
                        PermissionType.photoLibrary -> SheetType.photoLibraryPicker
                    },
                    fixture.router.sheet?.type,
                )
                assertEquals(
                    "While permission is pending",
                    model.patientNameTextController.text,
                )
                assertEquals(
                    1,
                    requests,
                )
                model.onDisappear()
            }
        }
    }

    @Test
    fun disappearanceRejectsALatePermissionResult() {
        compose.setContent {}
        for (type in PermissionType.entries) {
            val grant = CompletableDeferred<Boolean>()
            val started = CompletableDeferred<Unit>()
            val finished = CompletableDeferred<Unit>()
            val fixture =
                AndroidTestModuleFactory(
                    context,
                    permissionManager =
                        PermissionManagerDouble {
                            started.complete(
                                Unit,
                            )
                            val result =
                                withContext(
                                    NonCancellable,
                                ) {
                                    grant.await()
                                }
                            finished.complete(
                                Unit,
                            )
                            result
                        },
                )
            val model =
                ScanViewModel(
                    context =
                        InstrumentationRegistry.getInstrumentation()
                            .targetContext,
                    container = fixture.container,
                    router = fixture.router,
                    messager = fixture.messager,
                    getSettingsAI = fixture.getSettingsAI,
                    getNeuralModel = fixture.getNeuralModel,
                    onNeuralModelSelected =
                        fixture.onNeuralModelSelected,
                    getSubscriptionStatus =
                        fixture.getSubscriptionStatus,
                    observeSubscriptionStatus =
                        fixture.observeSubscriptionStatus,
                    onSubscriptionStatusUpdated =
                        fixture.onSubscriptionStatusUpdated,
                    onRefreshSubscriptionStatus =
                        fixture.onRefreshSubscriptionStatus,
                    observeExaminationChanges =
                        fixture.observeExaminationChanges,
                    getSelectedTemplate =
                        fixture.getSelectedTemplate,
                    onTemplateSelected =
                        fixture.onTemplateSelected,
                    onStartReportGeneration = { request ->
                        fixture.onStartReportGeneration(
                            request,
                            null,
                        )
                    },
                    onTemplateReset = {
                        fixture.onTemplateSelected(
                            null,
                        )
                    },
                )
            compose.runOnIdle {
                fixture.subscription.update(
                    fixture.subscriptionStatus(),
                )
                model.onAppear()
                invoke(
                    model,
                    fixture,
                    type,
                )
            }
            compose.waitUntil(
                5000,
            ) {
                started.isCompleted
            }
            compose.runOnIdle {
                model.onDisappear()
                grant.complete(
                    true,
                )
            }
            compose.waitUntil(
                5000,
            ) {
                finished.isCompleted
            }
            compose.runOnIdle {
                assertNull(
                    fixture.router.sheet,
                )
            }
        }
    }

    @Test
    fun galleryCompletionEncodesWithinTheLimitAndPreservesTheForm() {
        val repository = ScanDraftRepositoryDouble()
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeDraftRepository = { repository },
            )
        val model =
            ScanViewModel(
                context =
                    InstrumentationRegistry.getInstrumentation()
                        .targetContext,
                container = fixture.container,
                router = fixture.router,
                messager = fixture.messager,
                getSettingsAI = fixture.getSettingsAI,
                getNeuralModel = fixture.getNeuralModel,
                onNeuralModelSelected =
                    fixture.onNeuralModelSelected,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
                observeExaminationChanges =
                    fixture.observeExaminationChanges,
                getSelectedTemplate =
                    fixture.getSelectedTemplate,
                onTemplateSelected =
                    fixture.onTemplateSelected,
                onStartReportGeneration = { request ->
                    fixture.onStartReportGeneration(
                        request,
                        null,
                    )
                },
                onTemplateReset = {
                    fixture.onTemplateSelected(
                        null,
                    )
                },
            )
        compose.setContent {}
        compose.runOnIdle {
            model.onAppear()
            model.patientNameTextController.setText(
                "Preserved during import",
            )
            invoke(
                model,
                fixture,
                PermissionType.photoLibrary,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            fixture.router.sheet?.type == SheetType.photoLibraryPicker
        }
        val images =
            List(
                model.photoMaxCount + 1,
            ) {
                android.graphics.Bitmap.createBitmap(
                    4,
                    3,
                    android.graphics.Bitmap.Config.ARGB_8888,
                )
            }
        compose.runOnIdle {
            val arguments =
                fixture.router.sheet!!.arguments
                    as com.medical.doglyad.ai.module.photolibrarypicker.PhotoLibraryPickerArguments
            model.coordinator.dismissSheet()
            arguments.onComplete(
                images,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.photos.size == model.photoMaxCount && repository.photoWrites.isNotEmpty()
        }
        compose.runOnIdle {
            assertEquals(
                "Preserved during import",
                model.patientNameTextController.text,
            )
            assertEquals(
                model.photoMaxCount,
                repository.photoWrites.last().size,
            )
            assertTrue(
                images.all { it.isRecycled },
            )
            assertTrue(
                model.photos.all { it.thumbnailData != null },
            )
            model.onDisappear()
        }
    }

    private fun invoke(
        model: ScanViewModel,
        fixture: AndroidTestModuleFactory,
        type: PermissionType,
    ) {
        action(
            model,
            fixture,
            type,
        )()
    }

    private fun action(
        model: ScanViewModel,
        fixture: AndroidTestModuleFactory,
        type: PermissionType,
    ): () -> Unit {
        if (type == PermissionType.microphone) return model::onTapSpeech
        model.onTapImport()
        val arguments = fixture.router.sheet!!.arguments as ImportMediaArguments
        model.coordinator.dismissSheet()
        return when (type) {
            PermissionType.camera -> arguments.onTapCamera
            PermissionType.photoLibrary -> arguments.onTapGallery
            PermissionType.microphone ->
                error(
                    "Handled above",
                )
        }
    }
}
