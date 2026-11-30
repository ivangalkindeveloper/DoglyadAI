package com.medical.doglyad.ai.core.initialization

import io.ivangalkindeveloper.dependencyinitializer.*

internal val InitializationProcess.Companion.stepsTier4: StepSet<InitializationProcess>
    get() =
        StepSet(
            sync =
                listOf(
                    SyncInitializationStep(
                        title = "Service availability",
                    ) { process: InitializationProcess ->
                        if (!process.applicationConfig.isServiceAvailable)
                            throw InitializationError
                                .serviceUnavailable(
                                    process.applicationConfig
                                        .contactEmail,
                                )
                    },
                    SyncInitializationStep(
                        title = "Application version",
                    ) { process: InitializationProcess ->
                        if (
                            process.applicationConfig.actualVersion.major >
                                process.version
                                    .substringBefore(
                                        '.',
                                    )
                                    .toInt()
                        )
                            throw InitializationError
                                .newVersion(
                                    process.applicationConfig
                                        .update,
                                )
                    },
                    SyncInitializationStep(
                        title = "Network configuration",
                    ) { process: InitializationProcess ->
                        val network = process.applicationConfig.network
                        process.httpClient
                            .updateConfiguration(
                                network
                                    .timeoutIntervalForRequest,
                                network
                                    .timeoutIntervalForResource,
                            )
                    },
                ),
        )
