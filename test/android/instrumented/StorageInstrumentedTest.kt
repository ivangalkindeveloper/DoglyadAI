package com.medical.doglyad.ai.tests

import androidx.compose.runtime.*
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.module.storage.*
import com.medical.doglyad.ai.module.storageclearall.*
import com.medical.doglyad.ai.module.storageclearprotocols.*
import com.medical.doglyad.ai.module.storageclearspeechmodel.*
import com.medical.doglyad.ai.speech.*
import com.medical.doglyad.ai.ui.*
import io.ivangalkindeveloper.router.RouteScreen
import java.io.IOException
import java.nio.file.Files
import kotlinx.coroutines.*
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class StorageInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun whisperKitConfirmationDeletesOnlyItsModelCache() {
        val applicationContext = InstrumentationRegistry.getInstrumentation().targetContext
        val directory =
            Files.createTempDirectory(
                    applicationContext.cacheDir.toPath(),
                    "whisper-storage-",
                )
                .toFile()
        val modelDirectory =
            directory
                .resolve(
                    "model",
                )
                .apply { mkdirs() }
        modelDirectory
            .resolve(
                "verified.sha256",
            )
            .writeText(
                "test marker",
            )
        modelDirectory
            .resolve(
                "AudioEncoder.tflite",
            )
            .writeText(
                "test model",
            )
        val retained =
            directory
                .resolve(
                    "unrelated",
                )
                .apply {
                    writeText(
                        "retain",
                    )
                }
        val speechModel =
            DSpeechWhisperKitModel(
                modelDirectory,
                DSpeechWhisperKitRuntime(
                    applicationContext,
                    modelDirectory,
                ),
            )
        var clinicalCalls = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                onClinicalDataCleared = { clinicalCalls++ },
            )
        val model =
            makeModel(
                fixture,
                speechModel,
            )
        try {
            render(
                model,
            )
            compose
                .onNodeWithTag(
                    "storage.deleteSpeechModel",
                )
                .assertIsDisplayed()
                .performClick()
            compose.runOnIdle {
                assertTrue(
                    modelDirectory.exists(),
                )
                val confirmation =
                    StorageClearSpeechModelViewModel(
                        arguments =
                            fixture.router.sheet!!.arguments
                                as
                                StorageClearSpeechModelArguments,
                        container = fixture.container,
                        router = fixture.router,
                        getSettingsAI =
                            fixture.getSettingsAI,
                        getSubscriptionStatus =
                            fixture.getSubscriptionStatus,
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
                confirmation.onTapConfirm()
                assertNull(
                    fixture.router.sheet,
                )
            }
            compose.waitUntil(
                5000,
            ) {
                fixture.router.state.value.currentScreenEntry.route.type == ScreenType.scan
            }
            assertFalse(
                modelDirectory.exists(),
            )
            assertEquals(
                "retain",
                retained.readText(),
            )
            assertEquals(
                0,
                clinicalCalls,
            )
            assertEquals(
                DMessageType.success,
                fixture.messager.message.value?.type,
            )
        } finally {
            compose.runOnIdle { model.onDisappear() }
            directory.deleteRecursively()
        }
    }

    @Test
    fun reportDeletionClosesConfirmationFirstAndOnlyLeavesStorageAfterSuccess() {
        val gate = CompletableDeferred<Unit>()
        var calls = 0
        lateinit var fixture: AndroidTestModuleFactory
        fixture =
            AndroidTestModuleFactory(
                context,
                makeReportRepository = { repository ->
                    StorageReportRepositoryDouble(
                        repository,
                    ) { isAll ->
                        assertFalse(
                            isAll,
                        )
                        assertNull(
                            fixture.router.sheet,
                        )
                        calls++
                        gate.await()
                    }
                },
            )
        val model =
            makeModel(
                fixture,
            )
        render(
            model,
        )
        compose
            .onNodeWithTag(
                "storage.clearProtocols",
            )
            .performClick()
        compose.runOnIdle {
            val arguments = fixture.router.sheet!!.arguments as StorageClearProtocolsArguments
            val confirmation =
                StorageClearProtocolsViewModel(
                    arguments = arguments,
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
            confirmation.onTapConfirm()
            confirmation.onTapConfirm()
            assertNull(
                fixture.router.sheet,
            )
            assertEquals(
                ScreenType.storage,
                fixture.router.state.value.currentScreenEntry.route
                    .type,
            )
            assertTrue(
                model.state.value is StorageInitialState,
            )
            assertNull(
                fixture.messager.message.value,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            calls == 1
        }
        compose
            .onNodeWithTag(
                "storage.clearAll",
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
            fixture.router.state.value.currentScreenEntry.route.type == ScreenType.scan
        }
        assertEquals(
            DMessageType.success,
            fixture.messager.message.value?.type,
        )
    }

    @Test
    fun failedClearKeepsTheScreenAndRetryResetsToOnBoardingAfterSuccess() {
        var isFailure = true
        var calls = 0
        var notifications = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                onClinicalDataCleared = { notifications++ },
                makeReportRepository = { repository ->
                    StorageReportRepositoryDouble(
                        repository,
                    ) { isAll ->
                        assertTrue(
                            isAll,
                        )
                        calls++
                        if (isFailure) throw IOException()
                    }
                },
            )
        val model =
            makeModel(
                fixture,
            )
        render(
            model,
        )
        compose
            .onNodeWithTag(
                "storage.clearAll",
            )
            .performClick()
        compose.runOnIdle {
            confirmAll(
                fixture,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            model.state.value is StorageErrorState
        }
        compose.runOnIdle {
            assertEquals(
                ScreenType.storage,
                fixture.router.state.value.currentScreenEntry.route
                    .type,
            )
            assertEquals(
                DMessageType.error,
                fixture.messager.message.value?.type,
            )
            assertFalse(
                model.isSpeechModelAvailable,
            )
            assertEquals(
                0,
                notifications,
            )
            isFailure = false
        }
        compose
            .onNodeWithTag(
                "storage.clearAll",
            )
            .assertIsEnabled()
            .performClick()
        compose.runOnIdle {
            confirmAll(
                fixture,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            fixture.router.state.value.rootEntry.route.type == ScreenType.onBoarding
        }
        assertEquals(
            2,
            calls,
        )
        assertEquals(
            1,
            notifications,
        )
        assertTrue(
            fixture.router.state.value.screenEntries
                .isEmpty(),
        )
        assertEquals(
            DMessageType.success,
            fixture.messager.message.value?.type,
        )
    }

    @Test
    fun aConfirmationFromAClosedStorageRouteCannotStartDeletion() {
        var calls = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                makeReportRepository = {
                    StorageReportRepositoryDouble(
                        it,
                    ) {
                        calls++
                    }
                },
            )
        val model =
            makeModel(
                fixture,
            )
        render(
            model,
        )
        compose.runOnIdle {
            model.onTapClearAll()
            val confirmation = fixture.router.sheet!!.arguments as StorageClearAllArguments
            model.coordinator.dismissSheet()
            model.onTapBack()
            StorageClearAllViewModel(
                    arguments = confirmation,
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
        compose.waitForIdle()
        assertEquals(
            0,
            calls,
        )
        assertEquals(
            ScreenType.scan,
            fixture.router.state.value.currentScreenEntry.route
                .type,
        )
    }

    @Test
    fun backRejectsALateClearResultWithoutSuccessOrNavigation() {
        val started = CompletableDeferred<Unit>()
        val gate = CompletableDeferred<Unit>()
        val returned = CompletableDeferred<Unit>()
        var notifications = 0
        val fixture =
            AndroidTestModuleFactory(
                context,
                onClinicalDataCleared = { notifications++ },
                makeReportRepository = { repository ->
                    StorageReportRepositoryDouble(
                        repository,
                    ) {
                        started.complete(
                            Unit,
                        )
                        withContext(
                            NonCancellable,
                        ) {
                            gate.await()
                        }
                        returned.complete(
                            Unit,
                        )
                    }
                },
            )
        val model =
            makeModel(
                fixture,
            )
        render(
            model,
        )
        compose.runOnIdle {
            model.onTapClearAll()
            confirmAll(
                fixture,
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
            gate.complete(
                Unit,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            returned.isCompleted && notifications == 1
        }
        compose.runOnIdle {
            assertNull(
                fixture.messager.message.value,
            )
            assertEquals(
                ScreenType.scan,
                fixture.router.state.value.currentScreenEntry.route
                    .type,
            )
        }
    }

    @Test
    fun clearAllConfirmationCallsItsOwnerAfterDismissal() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        var calls = 0
        val model =
            StorageClearAllViewModel(
                arguments =
                    StorageClearAllArguments() {
                        assertNull(
                            fixture.router.sheet,
                        )
                        calls++
                    },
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
        compose.setContent {
            DThemeWrapperModifier {
                StorageClearAllBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            model.coordinator.sheet(
                SheetType.storageClearAll,
            )
        }
        compose
            .onNodeWithTag(
                "storageClearAll.confirm",
            )
            .assertIsEnabled()
            .performClick()
        assertEquals(
            1,
            calls,
        )
    }

    @Test
    fun otherConfirmationsForwardTheSameClosureContract() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        var calls = 0
        val reports =
            StorageClearProtocolsViewModel(
                arguments =
                    StorageClearProtocolsArguments() {
                        assertNull(
                            fixture.router.sheet,
                        )
                        calls++
                    },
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
        val speech =
            StorageClearSpeechModelViewModel(
                arguments =
                    StorageClearSpeechModelArguments() {
                        assertNull(
                            fixture.router.sheet,
                        )
                        calls++
                    },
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
        var isSpeech by
            mutableStateOf(
                false,
            )
        compose.setContent {
            DThemeWrapperModifier {
                if (isSpeech)
                    StorageClearSpeechModelBottomSheetView(
                        speech,
                    )
                else
                    StorageClearProtocolsBottomSheetView(
                        reports,
                    )
            }
        }
        compose.runOnIdle {
            reports.coordinator.sheet(
                SheetType.storageClearProtocols,
            )
        }
        compose
            .onNodeWithTag(
                "storageClearProtocols.confirm",
            )
            .performClick()
        compose.runOnIdle {
            assertEquals(
                1,
                calls,
            )
            isSpeech = true
            speech.coordinator.sheet(
                SheetType.storageClearSpeechModel,
            )
        }
        compose
            .onNodeWithTag(
                "storageClearSpeechModel.confirm",
            )
            .performClick()
        assertEquals(
            2,
            calls,
        )
    }

    @Test
    fun onlyClearAllResetsSharedSettingsAfterPersistence() {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        runBlocking {
            fixture.ultrasound.saveUserSettings(
                "synthetic@example.test",
                false,
                false,
                false,
                false,
            )
        }
        val model =
            makeModel(
                fixture,
            )
        render(
            model,
        )
        compose.runOnIdle {
            model.onTapClearProtocols()
            StorageClearProtocolsViewModel(
                    arguments =
                        fixture.router.sheet!!.arguments
                            as
                            StorageClearProtocolsArguments,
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
        assertEquals(
            "synthetic@example.test",
            fixture.ultrasound.userEmail,
        )
        assertFalse(
            fixture.ultrasound.isNeedPatientConsent,
        )
        lateinit var second: StorageViewModel
        compose.runOnIdle {
            second =
                makeModel(
                    fixture,
                )
            second.onAppear()
            second.onTapClearAll()
            confirmAll(
                fixture,
            )
        }
        compose.waitUntil(
            5000,
        ) {
            fixture.router.state.value.rootEntry.route.type == ScreenType.onBoarding
        }
        assertNull(
            fixture.ultrasound.userEmail,
        )
        assertTrue(
            fixture.ultrasound.isNeedPatientConsent,
        )
        assertTrue(
            fixture.ultrasound.isRecommendationsIncluded,
        )
        assertTrue(
            fixture.ultrasound.isPhotoRemarks,
        )
        assertTrue(
            fixture.ultrasound.isDescriptionRemarks,
        )
        assertEquals(
            com.medical.doglyad.ai.domain.TranscriberType
                .speechRecognizer,
            fixture.ultrasound.transcriberType,
        )
        compose.runOnIdle { second.onDisappear() }
    }

    private fun makeModel(
        fixture: AndroidTestModuleFactory,
        speechModel: DSpeechWhisperKitModel? = null,
    ): StorageViewModel {
        fixture.router.push(
            RouteScreen(
                ScreenType.storage,
            ),
        )
        return StorageViewModel(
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
            onClinicalDataCleared =
                fixture.onClinicalDataCleared,
            speechModel = speechModel,
        )
    }

    private fun render(
        model: StorageViewModel,
    ) {
        compose.setContent {
            DThemeWrapperModifier {
                DisposableEffect(
                    model,
                ) {
                    model.onAppear()
                    onDispose { model.onDisappear() }
                }
                StorageScreenView(
                    model,
                )
            }
        }
    }

    private fun confirmAll(
        fixture: AndroidTestModuleFactory,
    ) {
        StorageClearAllViewModel(
                arguments =
                    fixture.router.sheet!!.arguments
                        as StorageClearAllArguments,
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
}
