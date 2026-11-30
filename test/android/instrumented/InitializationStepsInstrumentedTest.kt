package com.medical.doglyad.ai.tests

import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.core.initialization.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.neuralmodel.*
import com.medical.doglyad.ai.utility.mock.UltrasoundExaminationReportPreviewFactory
import io.ivangalkindeveloper.dependencyinitializer.*
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class InitializationStepsInstrumentedTest constructor() {
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun storedSettingsAreNotRewrittenAndDoNotProbeOrReplaceTheSelectedParser() = runBlocking {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val process =
            InitializationProcessTestFactory(
                    context,
                    fixture,
                )
                .make()
        val base =
            process.ultrasoundExaminationNeuralModels.first {
                it.entitlement == SubscriptionType.base &&
                    it.accessibility == UltrasoundExaminationNeuralModelAccessibility.available
            }
        val stored =
            SettingsAI(
                TranscriberType.tOne,
                TranscriptParserType.geminiNano,
                base.id,
                true,
                0.25,
                701,
            )
        process.settingsAIRepository.saveSettings(
            stored,
        )
        val settings =
            InitializationSettingsRepositoryDouble(
                process.settingsAIRepository,
            )
        process.settingsAIRepository = settings
        val provider =
            InitializationGeminiNanoProviderDouble(
                false,
            )
        process.examinationNeuralModelFactory =
            DNeuralUltrasoundModelFactory(
                provider,
                DNeuralUltrasoundModelServer { _, _, _ ->
                    error(
                        "No HTTP",
                    )
                },
            )
        val result =
            DependencyInitializer(
                    createProcess = { process },
                    stepSets =
                        listOf(
                            InitializationProcess.stepsTier6,
                        ),
                )
                .run()
        assertNotNull(
            result,
        )
        assertEquals(
            stored,
            process.initialSettingsAI,
        )
        assertEquals(
            0,
            settings.saveCount,
        )
        assertEquals(
            0,
            provider.availabilityChecks,
        )
        assertEquals(
            0,
            provider.modelCreations,
        )
    }

    @Test
    fun invalidModelCorrectionPreservesAllOtherSettingsAndPropagatesFailedPersistence() =
        runBlocking {
            val fixture =
                AndroidTestModuleFactory(
                    context,
                )
            val process =
                InitializationProcessTestFactory(
                        context,
                        fixture,
                    )
                    .make()
            val stored =
                SettingsAI(
                    TranscriberType.tOne,
                    TranscriptParserType.server,
                    "removed-model",
                    true,
                    0.4,
                    801,
                )
            process.settingsAIRepository.saveSettings(
                stored,
            )
            val settings =
                InitializationSettingsRepositoryDouble(
                    process.settingsAIRepository,
                )
            process.settingsAIRepository = settings
            val failure =
                IOException(
                    "atomic save failed",
                )
            settings.beforeSave = { throw failure }
            var actualError: Throwable? = null
            var failedStep: String? = null
            val first =
                DependencyInitializer(
                        createProcess = { process },
                        stepSets =
                            listOf(
                                InitializationProcess
                                    .stepsTier6,
                            ),
                        onError = { error, _, step, _ ->
                            actualError = error
                            failedStep = step.title
                        },
                    )
                    .run()
            assertNull(
                first,
            )
            assertSame(
                failure,
                actualError,
            )
            assertEquals(
                "Stored AI settings",
                failedStep,
            )
            assertEquals(
                stored,
                settings.getSettings(),
            )
            settings.beforeSave = {}
            assertNotNull(
                DependencyInitializer(
                        createProcess = { process },
                        stepSets =
                            listOf(
                                InitializationProcess
                                    .stepsTier6,
                            ),
                    )
                    .run(),
            )
            val base =
                process.ultrasoundExaminationNeuralModels.first {
                    it.entitlement == SubscriptionType.base &&
                        it.accessibility == UltrasoundExaminationNeuralModelAccessibility.available
                }
            assertEquals(
                stored.copy(
                    selectedNeuralModelId = base.id,
                ),
                process.initialSettingsAI,
            )
            assertEquals(
                process.initialSettingsAI,
                settings.getSettings(),
            )
        }

    @Test
    fun newInstallationSelectsLocalParsingOnlyWhenReadyAndDoesNotCacheAvailability() = runBlocking {
        for (isAvailable in
            listOf(
                true,
                false,
            )) {
            val fixture =
                AndroidTestModuleFactory(
                    context,
                )
            val process =
                InitializationProcessTestFactory(
                        context,
                        fixture,
                    )
                    .make()
            val provider =
                InitializationGeminiNanoProviderDouble(
                    isAvailable,
                )
            process.examinationNeuralModelFactory =
                DNeuralUltrasoundModelFactory(
                    provider,
                    DNeuralUltrasoundModelServer { _, _, _ ->
                        error(
                            "No HTTP",
                        )
                    },
                )
            assertNotNull(
                DependencyInitializer(
                        createProcess = { process },
                        stepSets =
                            listOf(
                                InitializationProcess
                                    .stepsTier6,
                            ),
                    )
                    .run(),
            )
            assertEquals(
                if (isAvailable) TranscriptParserType.geminiNano
                else TranscriptParserType.server,
                process.initialSettingsAI
                    .transcriptParserType,
            )
            assertEquals(
                TranscriberType.speechRecognizer,
                process.initialSettingsAI.transcriberType,
            )
            assertEquals(
                1,
                provider.availabilityChecks,
            )
            assertEquals(
                0,
                provider.modelCreations,
            )
            provider.isAvailable = false
            try {
                process.examinationNeuralModelFactory.model(
                    true,
                )
                fail(
                    "Availability must be checked again",
                )
            } catch (
            error: DNeuralModelError,
            ) {
                assertEquals(
                    DNeuralModelError.Code.unavailable,
                    error.code,
                )
            }
            assertEquals(
                2,
                provider.availabilityChecks,
            )
        }
    }

    @Test
    fun finalTierRepairsRecentAndSelectedTypesAndInterruptsOldGenerations() = runBlocking {
        val fixture =
            AndroidTestModuleFactory(
                context,
            )
        val process =
            InitializationProcessTestFactory(
                    context,
                    fixture,
                )
                .make()
        process.settingsAIRepository.saveSettings(
            fixture.container.initialSettingsAI,
        )
        val repository = process.ultrasoundReportRepository
        val availableId = process.ultrasoundExaminationTypeDefault.id
        repository.setSelectedExaminationTypeId(
            "removed-type",
        )
        repository.setRecentExaminationTypeIds(
            listOf(
                "removed-type",
                availableId,
                availableId,
            ),
        )
        val original = UltrasoundExaminationReportPreviewFactory.makeReport()
        val report =
            original.copy(
                actualModelReport =
                    original.actualModelReport.copy(
                        generation =
                            original.actualModelReport.generation
                                .copy(
                                    status =
                                        UltrasoundReportGenerationStatus
                                            .generating,
                                ),
                    ),
            )
        repository.setReport(
            report,
        )
        assertNotNull(
            DependencyInitializer(
                    createProcess = { process },
                    stepSets =
                        listOf(
                            InitializationProcess.stepsTier6,
                        ),
                )
                .run(),
        )
        assertEquals(
            availableId,
            repository.getSelectedExaminationTypeId(),
        )
        assertEquals(
            listOf(
                availableId,
            ),
            repository.getRecentExaminationTypeIds(),
        )
        assertEquals(
            UltrasoundReportGenerationStatus.interrupted,
            repository
                .getReports(
                    1,
                    0,
                )
                .single()
                .actualModelReport
                .generation
                .status,
        )
    }

    @Test
    fun serviceAvailabilityGateProducesTheConfiguredContactWithoutStartingLaterSteps() =
        runBlocking {
            val fixture =
                AndroidTestModuleFactory(
                    context,
                )
            val process =
                InitializationProcessTestFactory(
                        context,
                        fixture,
                    )
                    .make()
            process.applicationConfig =
                process.applicationConfig.copy(
                    isServiceAvailable = false,
                    contactEmail = "contact@example.invalid",
                )
            var error: Throwable? = null
            var step: String? = null
            assertNull(
                DependencyInitializer(
                        createProcess = { process },
                        stepSets =
                            listOf(
                                InitializationProcess
                                    .stepsTier4,
                            ),
                        onError = { value, _, failed, _ ->
                            error = value
                            step = failed.title
                        },
                    )
                    .run(),
            )
            assertEquals(
                InitializationError.serviceUnavailable(
                    "contact@example.invalid",
                ),
                error,
            )
            assertEquals(
                "Service availability",
                step,
            )
        }

    @Test
    fun majorUpdateStopsInitializationWithAllServerDestinationsButMinorAndPatchDoNot() =
        runBlocking {
            val fixture =
                AndroidTestModuleFactory(
                    context,
                )
            for (version in
                listOf(
                    Version(
                        0,
                        99,
                        99,
                    ),
                    Version(
                        1,
                        0,
                        0,
                    ),
                    Version(
                        1,
                        99,
                        99,
                    ),
                    Version(
                        2,
                        0,
                        0,
                    ),
                )) {
                val process =
                    InitializationProcessTestFactory(
                            context,
                            fixture,
                        )
                        .make()
                process.applicationConfig =
                    process.applicationConfig.copy(
                        actualVersion = version,
                    )
                var error: Throwable? = null
                var failedStep: String? = null
                val result =
                    DependencyInitializer(
                            createProcess = { process },
                            stepSets =
                                listOf(
                                    InitializationProcess
                                        .stepsTier4,
                                ),
                            onError = { value, _, step, _ ->
                                error = value
                                failedStep = step.title
                            },
                        )
                        .run()
                if (version.major > 1) {
                    assertNull(
                        result,
                    )
                    assertEquals(
                        "Application version",
                        failedStep,
                    )
                    assertEquals(
                        InitializationError.newVersion(
                            process.applicationConfig.update,
                        ),
                        error,
                    )
                } else {
                    assertNotNull(
                        result,
                    )
                    assertNull(
                        error,
                    )
                }
            }
        }
}
