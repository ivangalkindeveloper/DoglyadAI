package com.medical.doglyad.ai.tests

import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.core.environment.*
import com.medical.doglyad.ai.core.initialization.*
import com.medical.doglyad.ai.database.*
import io.ivangalkindeveloper.dependencyinitializer.*
import java.io.IOException
import kotlinx.coroutines.runBlocking
import org.junit.Assert.*
import org.junit.Test

class LocalDataResetInitializationTest constructor() {
    private val context
        get() = InstrumentationRegistry.getInstrumentation().context

    @Test
    fun resetRequiresExplicitArgumentLocalApplicationAndDevelopmentEnvironment() = runBlocking {
        for (id in
            listOf(
                "com.medical.doglyad.ai.local",
                "com.medical.doglyad.ai.development",
                "com.medical.doglyad.ai",
            )) {
            for (environment in EnvironmentType.entries) {
                for (isClean in
                    listOf(
                        false,
                        true,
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
                    val storage = MemoryKeyValueStore()
                    process.securityDatabase =
                        DSecurityDatabase(
                            storage,
                        )
                    process.environment =
                        EnvironmentBase(
                            environment,
                            "https://fixture.invalid",
                        )
                    process.database.setOnBoardingCompleted(
                        true,
                    )
                    process.securityDatabase
                        .setBillingIdentity(
                            BillingIdentityDB(
                                "owner",
                                "token",
                            ),
                        )
                    process.securityDatabase
                        .setPendingPaymentData(
                            "owner",
                            "pending",
                        )
                    assertNotNull(
                        DependencyInitializer(
                                createProcess = { process },
                                stepSets =
                                    listOf(
                                        InitializationProcess
                                            .stepsTier2(
                                                if (isClean)
                                                    listOf(
                                                        "--reset-local-data",
                                                    )
                                                else
                                                    emptyList(),
                                                id,
                                            ),
                                    ),
                            )
                            .run(),
                    )
                    val isReset =
                        isClean &&
                            id.endsWith(
                                ".local",
                            ) &&
                            environment == EnvironmentType.development
                    assertEquals(
                        !isReset,
                        process.database
                            .getOnBoardingCompleted(),
                    )
                    assertEquals(
                        if (isReset) null else "owner",
                        process.securityDatabase
                            .fetchBillingIdentity()
                            ?.ownerId,
                    )
                    assertEquals(
                        if (isReset) null else "pending",
                        process.securityDatabase
                            .getPendingPaymentData(),
                    )
                }
            }
        }
    }

    @Test
    fun failedClearStopsBeforeRegistrationAndCanBeRetried() = runBlocking {
        for (isSecureFailure in
            listOf(
                false,
                true,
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
            val storage = MemoryKeyValueStore()
            process.securityDatabase =
                DSecurityDatabase(
                    storage,
                )
            process.database.setOnBoardingCompleted(
                true,
            )
            process.securityDatabase.setBillingIdentity(
                BillingIdentityDB(
                    "owner",
                    "token",
                ),
            )
            val failureStorage = if (isSecureFailure) storage else fixture.database.storage
            failureStorage.beforeCommit = {
                throw IOException(
                    "synthetic clear failure",
                )
            }
            var isNextTierStarted = false
            var failedStep: String? = null
            val steps =
                listOf(
                    InitializationProcess.stepsTier2(
                        listOf(
                            "--reset-local-data",
                        ),
                    ),
                    StepSet(
                        sync =
                            listOf(
                                SyncInitializationStep<
                                    InitializationProcess
                                >(
                                    title = "Registration",
                                ) {
                                    isNextTierStarted = true
                                },
                            ),
                    ),
                )
            assertNull(
                DependencyInitializer(
                        createProcess = { process },
                        stepSets = steps,
                        onError = { _, _, step, _ ->
                            failedStep = step.title
                        },
                    )
                    .run(),
            )
            assertEquals(
                "Local data reset",
                failedStep,
            )
            assertFalse(
                isNextTierStarted,
            )
            assertEquals(
                !isSecureFailure,
                process.database.getOnBoardingCompleted(),
            )
            assertEquals(
                "owner",
                process.securityDatabase
                    .fetchBillingIdentity()
                    ?.ownerId,
            )
            failureStorage.beforeCommit = {}
            assertNotNull(
                DependencyInitializer(
                        createProcess = { process },
                        stepSets = steps,
                    )
                    .run(),
            )
            assertTrue(
                isNextTierStarted,
            )
            assertFalse(
                process.database.getOnBoardingCompleted(),
            )
            assertNull(
                process.securityDatabase
                    .fetchBillingIdentity(),
            )
        }
    }
}
