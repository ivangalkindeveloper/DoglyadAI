package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.application.coordinator.*
import com.medical.doglyad.ai.application.router.ScreenType
import com.medical.doglyad.ai.domain.*
import java.time.Instant
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class InitialNavigationContextTest constructor() {
    private val date = "2026-11-16T00:00:00Z"

    private val config =
        Json { ignoreUnknownKeys = true }
            .decodeFromJsonElement<ApplicationConfig>(
                Json.parseToJsonElement(
                        checkNotNull(
                                javaClass.getResource(
                                    "/response-ru.json",
                                ),
                            )
                            .readText(),
                    )
                    .jsonObject
                    .getValue(
                        "application",
                    ),
            )
            .let {
                it.copy(
                    legal =
                        it.legal.copy(
                            legalDate = date,
                        ),
                )
            }

    private fun route(
        isCompleted: Boolean,
        typeID: String?,
        acceptedDate: String?,
        count: Int,
        subscriptionMode: SubscriptionMode =
            SubscriptionMode(
                SubscriptionMode.Mode.standard,
            ),
    ): ScreenType =
        Coordinator.initialRoute(
                InitialNavigationContext(
                    config.copy(
                        subscriptionMode = subscriptionMode,
                    ),
                    isCompleted,
                    typeID,
                    acceptedDate?.let(
                        Instant::parse,
                    ),
                    count,
                    null,
                ),
            )
            .type

    @Test
    fun fullAccessOpensScanWithoutPurchase() {
        val mode =
            SubscriptionMode(
                SubscriptionMode.Mode.fullAccess,
                SubscriptionType.pro,
            )
        assertEquals(
            ScreenType.scan,
            route(
                true,
                "type",
                date,
                0,
                mode,
            ),
        )
        assertEquals(
            SubscriptionFeatureAvailability.available,
            mode.availability(
                SubscriptionPaidFeature.sendingReportByEmail,
                null,
            ),
        )
    }

    @Test
    fun newInstallOpensOnboarding() =
        assertEquals(
            ScreenType.onBoarding,
            route(
                false,
                null,
                null,
                0,
            ),
        )

    @Test
    fun missingTypeRequiresOnboarding() =
        assertEquals(
            ScreenType.onBoarding,
            route(
                true,
                null,
                date,
                0,
            ),
        )

    @Test
    fun changedLegalDatePrecedesPaywall() =
        assertEquals(
            ScreenType.legalUpdate,
            route(
                true,
                "type",
                "2026-10-01T00:00:00Z",
                0,
            ),
        )

    @Test
    fun timezoneEquivalentLegalDateIsAccepted() =
        assertEquals(
            ScreenType.scan,
            route(
                true,
                "type",
                "2026-11-16T03:00:00+03:00",
                1,
            ),
        )

    @Test
    fun newUnsubscribedUserSeesPaywall() =
        assertEquals(
            ScreenType.subscriptionPaywall,
            route(
                true,
                "type",
                date,
                0,
            ),
        )

    @Test
    fun historyRemainsAvailableWithoutSubscription() =
        assertEquals(
            ScreenType.scan,
            route(
                true,
                "type",
                date,
                2,
            ),
        )
}
