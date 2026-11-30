package com.medical.doglyad.ai.core.initialization

import com.medical.doglyad.ai.domain.Language
import io.ivangalkindeveloper.dependencyinitializer.*

internal val InitializationProcess.Companion.stepsTier3: StepSet<InitializationProcess>
    get() =
        StepSet(
            async =
                listOf(
                    AsyncInitializationStep(
                        title = "Anonymous billing identity",
                    ) { process: InitializationProcess ->
                        process.subscriptionBackendRepository.configureIdentity()
                    },
                    AsyncInitializationStep(
                        title = "Application config",
                    ) { process: InitializationProcess ->
                        process.applicationConfig =
                            process.json.decodeFromString(
                                process.httpClient.get(
                                    "/application_config",
                                ),
                            )
                        process.language =
                            Language(
                                process.applicationConfig
                                    .locale,
                                process
                                    .preferredLanguageIdentifiers,
                            )
                    },
                ),
        )
