package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.R
import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.application.error.*
import com.medical.doglyad.ai.application.root.*
import com.medical.doglyad.ai.core.initialization.*
import com.medical.doglyad.ai.domain.UpdateConfig
import com.medical.doglyad.ai.utility.store.StoreFactory
import com.medical.doglyad.ai.utility.store.StoreType
import java.io.IOException
import org.junit.Assert.*
import org.junit.Test

class InitializationStateTest constructor() {
    private val update =
        UpdateConfig(
            "https://example.invalid/rustore",
            "https://example.invalid/google?token=secret",
        )

    @Test
    fun availabilityErrorsSelectTheirDescriptionAndAnalyticsCategory() {
        val email = "support@example.com"
        val cases =
            listOf(
                Triple(
                    InitializationError.serviceUnavailable(
                        email,
                    ),
                    R.string.service_unavailable_description,
                    "service_unavailable",
                ),
                Triple(
                    InitializationError
                        .serviceUnavailableFromCountry(
                            email,
                        ),
                    R.string
                        .service_country_unavailable_description,
                    "service_unavailable_from_country",
                ),
                Triple(
                    InitializationError
                        .serviceUnavailableFromUnknownCountry(
                            email,
                        ),
                    R.string
                        .service_country_unknown_description,
                    "service_unavailable_from_unknown_country",
                ),
            )
        for ((error, description, category) in cases) {
            val model =
                ErrorRootViewModel(
                    error,
                    null,
                    {},
                    StoreFactory { null },
                )
            val state = model.state.value as ErrorRootServiceUnavailableErrorState
            assertEquals(
                description,
                state.descriptionResource,
            )
            assertEquals(
                email,
                state.email,
            )
            assertEquals(
                category,
                AnalyticsParameters.initializationError(
                        state.error,
                    )
                    .firebaseParameters["error"],
            )
        }
    }

    @Test
    fun typedErrorsDrivePresentationAndDoNotTreatStorageFailuresAsOffline() {
        val errors =
            listOf(
                InitializationError.noInternetConnection to
                    ErrorRootOfflineErrorState::class,
                InitializationError.serviceUnavailable(
                    "support@example.invalid",
                ) to
                    ErrorRootServiceUnavailableErrorState::class,
                InitializationError.newVersion(
                    update,
                ) to ErrorRootNewVersionState::class,
                InitializationError.ultrasoundExaminationTypesEmpty to
                    ErrorRootUnknownErrorState::class,
                InitializationError.ultrasoundExaminationNeuralModelsEmpty to
                    ErrorRootUnknownErrorState::class,
                InitializationError.common to
                    ErrorRootUnknownErrorState::class,
                IOException(
                    "a private storage path",
                ) to ErrorRootUnknownErrorState::class,
            )
        for ((error, stateType) in errors) {
            val model =
                ErrorRootViewModel(
                    error,
                    null,
                    {},
                    StoreFactory { null },
                )
            assertEquals(
                stateType,
                model.state.value::class,
            )
            assertSame(
                error,
                model.state.value.error,
            )
        }
    }

    @Test
    fun retryKeepsItsTypedIdentityAndAssociatedErrorsKeepTheirData() {
        assertEquals(
            ApplicationRootViewType.splash,
            ApplicationRootInitialState().id,
        )
        assertEquals(
            ApplicationRootViewType.splash,
            ApplicationRootLoadingState().id,
        )
        assertEquals(
            ApplicationRootLoadingState(),
            ApplicationRootLoadingState(),
        )
        val failure =
            ApplicationRootErrorState(
                InitializationError.serviceUnavailable(
                    "one@example.invalid",
                ),
            )
        assertEquals(
            ApplicationRootViewType.error,
            ApplicationRootLoadingState(
                    failure,
                )
                .id,
        )
        assertSame(
            failure,
            ApplicationRootLoadingState(
                    failure,
                )
                .previousFailure,
        )
        assertEquals(
            failure,
            ApplicationRootErrorState(
                InitializationError.serviceUnavailable(
                    "one@example.invalid",
                ),
            ),
        )
        assertNotEquals(
            failure,
            ApplicationRootErrorState(
                InitializationError.serviceUnavailable(
                    "two@example.invalid",
                ),
            ),
        )
        assertNotEquals(
            ApplicationRootErrorState(
                IOException(
                    "one",
                ),
            ),
            ApplicationRootErrorState(
                IOException(
                    "two",
                ),
            ),
        )
    }

    @Test
    fun analyticsAndLogsContainOnlyTheErrorCategoryOrType() {
        val events = mutableListOf<Pair<String, Map<String, Any>>>()
        val urls = mutableListOf<String>()
        val analytics =
            AnalyticsManager(
                logEvent = { name, parameters ->
                    events.add(
                        name to parameters,
                    )
                },
            )
        val error =
            InitializationError.newVersion(
                update,
            )
        val model =
            ErrorRootViewModel(
                error,
                analytics,
                urls::add,
                StoreFactory { "com.android.vending" },
            )
        model.onAppear()
        model.onTapNewVersionUpdate(
            StoreType.googlePlay,
        )
        assertEquals(
            listOf(
                error.update.googlePlayUpdateUrl,
            ),
            urls,
        )
        assertFalse(
            events
                .toString()
                .contains(
                    "secret",
                ),
        )
        assertEquals(
            mapOf(
                "error" to "new_version",
            ),
            AnalyticsParameters.initializationError(
                    error,
                )
                .firebaseParameters,
        )
        val unknown =
            IOException(
                "private response and credentials",
            )
        assertEquals(
            "java.io.IOException",
            InitializationLogger.failureDescription(
                unknown,
            ),
        )
        assertEquals(
            mapOf(
                "error" to "unknown",
            ),
            AnalyticsParameters.initializationError(
                    unknown,
                )
                .firebaseParameters,
        )
        assertEquals(
            mapOf(
                "error" to "service_unavailable",
            ),
            AnalyticsParameters.initializationError(
                    InitializationError.serviceUnavailable(
                        "private@example.invalid",
                    ),
                )
                .firebaseParameters,
        )
    }
}
