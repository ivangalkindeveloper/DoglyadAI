package com.medical.doglyad.ai.core.initialization

import com.medical.doglyad.ai.application.l10n.L10N
import com.medical.doglyad.ai.neuralmodel.*
import io.ivangalkindeveloper.dependencyinitializer.*

internal val InitializationProcess.Companion.stepsTier5: StepSet<InitializationProcess>
    get() =
        StepSet(
            async =
                listOf(
                    AsyncInitializationStep(
                        title = "L10N",
                    ) { process: InitializationProcess ->
                        process.l10n =
                            L10N(
                                process.json
                                    .decodeFromString(
                                        process.httpClient
                                            .get(
                                                "/l10n",
                                            ),
                                    ),
                            )
                    },
                    AsyncInitializationStep(
                        title =
                            "Ultrasound examination types",
                    ) { process: InitializationProcess ->
                        process.ultrasoundExaminationTypeGroups =
                            process.json.decodeFromString(
                                process.httpClient.get(
                                    "/ultrasound/examination_types",
                                ),
                            )
                        val types =
                            process.ultrasoundExaminationTypeGroups.flatMap { it.examinationTypes }
                        process.ultrasoundExaminationTypeDefault =
                            types.firstOrNull()
                                ?: throw InitializationError.ultrasoundExaminationTypesEmpty
                        process.ultrasoundExaminationTypesById = types.associateBy { it.id }
                    },
                    AsyncInitializationStep(
                        title =
                            "Ultrasound examination neural models",
                    ) { process: InitializationProcess ->
                        process.ultrasoundExaminationNeuralModels =
                            process.json.decodeFromString(
                                process.httpClient.get(
                                    "/ultrasound/examination_neural_models",
                                ),
                            )
                        process.ultrasoundExaminationNeuralModelDefault =
                            process.ultrasoundExaminationNeuralModels.firstOrNull()
                                ?: throw InitializationError.ultrasoundExaminationNeuralModelsEmpty
                        process.ultrasoundExaminationNeuralModelsById =
                            process.ultrasoundExaminationNeuralModels.associateBy { it.id }
                    },
                    AsyncInitializationStep(
                        title =
                            "Ultrasound dictation model factory",
                    ) { process: InitializationProcess ->
                        val config = process.applicationConfig.ultrasound.examinationNeuralModel
                        process.examinationNeuralModelFactory =
                            DNeuralUltrasoundModelFactory(
                                proposalPrompt =
                                    config.proposalPrompt,
                                parameters =
                                    DNeuralGenerationParameters(
                                        config.temperature,
                                        config.maxTokens,
                                        config
                                            .maxContextTokens,
                                    ),
                                parseTranscript =
                                    process.ultrasoundReportRepository::
                                        parseTranscript,
                            )
                    },
                    AsyncInitializationStep(
                        title = "Subscription",
                    ) { process: InitializationProcess ->
                        process.subscriptionBackendRepository.configureIdentity()
                        if (process.applicationConfig.subscriptionMode.isFullAccess)
                            return@AsyncInitializationStep
                        process.initialSubscriptionStatus =
                            process.subscriptionBackendRepository
                                .fetchStatus(
                                    process.applicationConfig
                                        .entitlements,
                                )
                    },
                    AsyncInitializationStep(
                        title =
                            "Initial ultrasound conclusions",
                    ) { process: InitializationProcess ->
                        process.initialUltrasoundReportsCount =
                            process.ultrasoundReportRepository.getReportsCount()
                    },
                ),
        )
