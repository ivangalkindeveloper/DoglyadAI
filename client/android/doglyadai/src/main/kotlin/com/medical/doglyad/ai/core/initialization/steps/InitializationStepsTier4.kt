package com.medical.doglyad.ai.core.initialization

import com.medical.doglyad.ai.domain.ServiceAvailability
import io.ivangalkindeveloper.dependencyinitializer.*

internal val InitializationProcess.Companion.stepsTier4: StepSet<InitializationProcess>
    get() =
        StepSet(
            sync =
                listOf(
                    SyncInitializationStep(
                        title = "Service availability",
                    ) { process: InitializationProcess ->
                        val config = process.applicationConfig
                        if (!config.isServiceAvailable)
                            throw InitializationError
                                .serviceUnavailable(
                                    config.contactEmail,
                                )
                        when (config.serviceAvailability) {
                            ServiceAvailability.available -> Unit
                            ServiceAvailability.countryUnavailable ->
                                throw InitializationError
                                    .serviceUnavailableFromCountry(
                                        config.contactEmail,
                                    )
                            ServiceAvailability.countryUnknown ->
                                throw InitializationError
                                    .serviceUnavailableFromUnknownCountry(
                                        config.contactEmail,
                                    )
                        }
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
