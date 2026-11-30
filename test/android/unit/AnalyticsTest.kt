package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.application.analytics.*
import com.medical.doglyad.ai.core.environment.EnvironmentType
import org.junit.Assert.*
import org.junit.Test

class AnalyticsTest constructor() {
    @Test
    fun disabledPreviewDoesNotConsumeTheOncePerProcessApplicationEvent() {
        val events = mutableListOf<Pair<String, Map<String, Any>>>()
        val sink: (String, Map<String, Any>) -> Unit = { event, values ->
            events.add(
                event to values,
            )
        }
        AnalyticsManager(
                isEnabled = false,
                logEvent = sink,
            )
            .applicationOpened(
                EnvironmentType.development,
                "test",
            )
        AnalyticsManager(
                logEvent = sink,
            )
            .applicationOpened(
                EnvironmentType.production,
                "1.0.0",
            )
        AnalyticsManager(
                logEvent = sink,
            )
            .applicationOpened(
                EnvironmentType.production,
                "1.0.0",
            )
        assertEquals(
            listOf(
                "application_opened" to
                    mapOf(
                        "app_version" to "1.0.0",
                        "environment" to "production",
                    ),
            ),
            events,
        )
    }

    @Test
    fun parametersKeepTheirSnapshotAndUseFirebaseSupportedNumericValues() {
        val input =
            mutableMapOf<AnalyticsParameter, AnalyticsValue>(
                AnalyticsParameter.hasCurrentValue to
                    AnalyticsValue.Bool(
                        true,
                    ),
                AnalyticsParameter.itemCount to
                    AnalyticsValue.Int(
                        3,
                    ),
            )
        val snapshot =
            AnalyticsParameters(
                input,
            )
        input.clear()
        val merged =
            snapshot.merging(
                AnalyticsParameters(
                    mapOf(
                        AnalyticsParameter.itemCount to
                            AnalyticsValue.Int(
                                5,
                            ),
                    ),
                ),
            )
        assertEquals(
            mapOf(
                "has_current_value" to 1L,
                "item_count" to 3L,
            ),
            snapshot.firebaseParameters,
        )
        assertEquals(
            mapOf(
                "has_current_value" to 1L,
                "item_count" to 5L,
            ),
            merged.firebaseParameters,
        )
    }

    @Test
    fun documentAnalyticsContainsOnlyTheDocumentKind() {
        assertEquals(
            mapOf(
                "document" to "privacy_policy",
            ),
            AnalyticsParameters.document(
                    "https://example.invalid/privacy-policy/?private=test",
                )
                .firebaseParameters,
        )
        assertEquals(
            mapOf(
                "document" to "terms_and_conditions",
            ),
            AnalyticsParameters.document(
                    "https://example.invalid/terms-and-conditions/",
                )
                .firebaseParameters,
        )
        assertEquals(
            mapOf(
                "document" to "other",
            ),
            AnalyticsParameters.document(
                    "https://example.invalid/?path=privacy-policy",
                )
                .firebaseParameters,
        )
    }
}
