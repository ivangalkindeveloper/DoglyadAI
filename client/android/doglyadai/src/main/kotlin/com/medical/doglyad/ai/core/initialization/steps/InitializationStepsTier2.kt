package com.medical.doglyad.ai.core.initialization

import com.medical.doglyad.ai.BuildConfig
import com.medical.doglyad.ai.core.environment.EnvironmentType
import io.ivangalkindeveloper.dependencyinitializer.*

internal fun InitializationProcess.Companion.stepsTier2(
    arguments: List<String> = emptyList(),
    bundleIdentifier: String = BuildConfig.APPLICATION_ID,
): StepSet<InitializationProcess> =
    StepSet(
        async =
            listOf(
                AsyncInitializationStep(
                    title = "Local data reset",
                ) { process: InitializationProcess ->
                    if (
                        BuildConfig.DEBUG &&
                            process.environment.type == EnvironmentType.development &&
                            bundleIdentifier == "com.medical.doglyad.ai.local" &&
                            arguments.contains(
                                "--reset-local-data",
                            )
                    ) {
                        process.database.clearAll()
                        process.securityDatabase.clearAll()
                    }
                },
            ),
    )
