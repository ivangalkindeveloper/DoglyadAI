package com.medical.doglyad.ai.core.initialization

import com.medical.doglyad.ai.application.coordinator.*
import com.medical.doglyad.ai.domain.*
import io.ivangalkindeveloper.dependencyinitializer.*
import java.time.Instant

internal val InitializationProcess.Companion.stepsTier6: StepSet<InitializationProcess>
    get() =
        StepSet(
            async =
                listOf(
                    AsyncInitializationStep(
                        title =
                            "Interrupted report generations",
                    ) { process: InitializationProcess ->
                        process.ultrasoundReportRepository.interruptPendingGenerations()
                    },
                    AsyncInitializationStep(
                        title = "Recent examination types",
                    ) { process: InitializationProcess ->
                        val repository = process.ultrasoundReportRepository
                        val recentIds = repository.getRecentExaminationTypeIds()
                        repository
                            .setRecentExaminationTypeIds(
                                UltrasoundExaminationRecentTypes
                                    .available(
                                        recentIds,
                                        process.ultrasoundExaminationTypesById
                                            .keys,
                                    ),
                            )
                    },
                    AsyncInitializationStep(
                        title = "Selected examination type",
                    ) { process: InitializationProcess ->
                        val repository = process.ultrasoundReportRepository
                        val id = repository.getSelectedExaminationTypeId()
                        if (id != null && id !in process.ultrasoundExaminationTypesById)
                            repository
                                .setSelectedExaminationTypeId(
                                    process.ultrasoundExaminationTypeDefault
                                        .id,
                                )
                    },
                    AsyncInitializationStep(
                        title = "Stored AI settings",
                    ) { process: InitializationProcess ->
                        val repository = process.settingsAIRepository
                        val storedSettings = repository.getSettings()
                        val selected =
                            storedSettings
                                ?.selectedNeuralModelId
                                ?.let(
                                    process.ultrasoundExaminationNeuralModelsById::
                                        get,
                                )
                        val isSelectionAllowed =
                            selected != null &&
                                selected.accessibility ==
                                    UltrasoundExaminationNeuralModelAccessibility.available &&
                                when (selected.entitlement) {
                                    SubscriptionType.base -> true
                                    SubscriptionType.pro ->
                                        (process.applicationConfig.subscriptionMode.tier
                                            ?: process.initialSubscriptionStatus?.type) ==
                                            SubscriptionType.pro
                                }
                        val resolvedModelId =
                            if (isSelectionAllowed) selected.id
                            else
                                (process.ultrasoundExaminationNeuralModels.firstOrNull {
                                        it.entitlement == SubscriptionType.base &&
                                            it.accessibility ==
                                                UltrasoundExaminationNeuralModelAccessibility
                                                    .available
                                    } ?: process.ultrasoundExaminationNeuralModelDefault)
                                    .id
                        val settings =
                            SettingsAI(
                                transcriberType =
                                    storedSettings?.transcriberType
                                        ?: TranscriberType
                                            .speechRecognizer,
                                transcriptParserType =
                                    storedSettings?.transcriptParserType
                                        ?: if (
                                            process.examinationNeuralModelFactory
                                                .isGeminiNanoAvailable()
                                        )
                                            TranscriptParserType.geminiNano
                                        else
                                            TranscriptParserType
                                                .server,
                                selectedNeuralModelId =
                                    resolvedModelId,
                                isMarkdown =
                                    storedSettings?.isMarkdown
                                        ?: false,
                                temperature =
                                    storedSettings
                                        ?.temperature,
                                maxTokens =
                                    storedSettings?.maxTokens,
                            )
                        if (settings != storedSettings)
                            repository.saveSettings(
                                settings,
                            )
                        process.initialSettingsAI = settings
                    },
                    AsyncInitializationStep(
                        title = "Stored user settings",
                    ) { process: InitializationProcess ->
                        val repository = process.userSettingsRepository
                        process.initialUserSettings =
                            UserSettings(
                                repository.getUserEmail(),
                                repository
                                    .getIsNeedPatientConsent(),
                                repository
                                    .getIsRecommendationsIncluded(),
                                repository
                                    .getIsPhotoRemarks(),
                                repository
                                    .getIsDescriptionRemarks(),
                                repository
                                    .getIsRemarksVisible(),
                            )
                    },
                    AsyncInitializationStep(
                        title = "Initial navigation",
                    ) { process: InitializationProcess ->
                        process.initialRoute =
                            Coordinator.initialRoute(
                                    InitialNavigationContext(
                                        process
                                            .applicationConfig,
                                        process.sharedRepository
                                            .isOnBoardingCompleted(),
                                        process.ultrasoundReportRepository
                                            .getSelectedExaminationTypeId(),
                                        process.sharedRepository
                                            .getAcceptedLegalDocumentDate()
                                            ?.let(
                                                Instant::
                                                    parse,
                                            ),
                                        process
                                            .initialUltrasoundReportsCount,
                                        process
                                            .initialSubscriptionStatus,
                                    ),
                                )
                                .type
                    },
                ),
        )
