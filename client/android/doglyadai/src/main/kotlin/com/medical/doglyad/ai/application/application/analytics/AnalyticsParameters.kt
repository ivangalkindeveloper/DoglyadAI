package com.medical.doglyad.ai.application.analytics

import com.medical.doglyad.ai.domain.SubscriptionType
import com.medical.doglyad.ai.neuralmodel.*
import com.medical.doglyad.ai.speech.*
import java.time.Duration
import java.time.Instant

class AnalyticsParameters
constructor(
    values: Map<AnalyticsParameter, AnalyticsValue> =
        emptyMap(),
) {
    private val values = values.toMap()

    val firebaseParameters: Map<String, Any>
        get() = values.mapKeys { it.key.rawValue }.mapValues { it.value.firebaseValue }

    fun merging(
        other: AnalyticsParameters,
    ): AnalyticsParameters =
        AnalyticsParameters(
            values + other.values,
        )

    companion object {
        val empty = AnalyticsParameters()

        fun initializationError(
            error: Throwable,
        ): AnalyticsParameters =
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.error to
                        AnalyticsValue.String(
                            when (error) {
                                com.medical.doglyad.ai.core.initialization.InitializationError
                                    .noInternetConnection -> "no_internet_connection"
                                is com.medical.doglyad.ai.core.initialization.InitializationError.serviceUnavailable ->
                                    "service_unavailable"
                                is com.medical.doglyad.ai.core.initialization.InitializationError.newVersion ->
                                    "new_version"
                                com.medical.doglyad.ai.core.initialization.InitializationError
                                    .ultrasoundExaminationTypesEmpty -> "examination_types_empty"
                                com.medical.doglyad.ai.core.initialization.InitializationError
                                    .ultrasoundExaminationNeuralModelsEmpty -> "neural_models_empty"
                                com.medical.doglyad.ai.core.initialization.InitializationError
                                    .common -> "common"
                                else -> "unknown"
                            },
                        ),
                ),
            )

        fun speechToggle(
            recordingStatus: DSpeechRecordingStatus,
        ): AnalyticsParameters =
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.source to
                        AnalyticsValue.String(
                            recordingStatus.name,
                        ),
                ),
            )

        fun dictationReviewed(
            completion: DSpeechCompletion,
        ): AnalyticsParameters =
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.result to
                        AnalyticsValue.String(
                            completion.name,
                        ),
                ),
            )

        fun voiceProposalApplied(
            proposals:
                List<DNeuralUltrasoundVoiceFieldProposal>,
            source: AnalyticsVoiceProposalSource,
        ): AnalyticsParameters =
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.source to
                        AnalyticsValue.String(
                            source.rawValue,
                        ),
                    AnalyticsParameter.itemCount to
                        AnalyticsValue.Int(
                            proposals.size,
                        ),
                    AnalyticsParameter.warningCount to
                        AnalyticsValue.Int(
                            proposals.sumOf {
                                it.warnings.size
                            },
                        ),
                ),
            )

        fun voiceProposalsGenerated(
            proposal: DNeuralUltrasoundDictationProposal,
            startedAt: Instant,
            completedAt: Instant = Instant.now(),
        ): AnalyticsParameters =
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.itemCount to
                        AnalyticsValue.Int(
                            proposal.proposals.size,
                        ),
                    AnalyticsParameter.warningCount to
                        AnalyticsValue.Int(
                            proposal.proposals.sumOf {
                                it.warnings.size
                            },
                        ),
                    AnalyticsParameter.durationMs to
                        AnalyticsValue.Int(
                            Duration.between(
                                    startedAt,
                                    completedAt,
                                )
                                .toMillis()
                                .toInt(),
                        ),
                ),
            )

        fun neuralModelSelection(
            currentModelId: String?,
        ): AnalyticsParameters =
            AnalyticsParameters(
                buildMap {
                    put(
                        AnalyticsParameter.hasCurrentValue,
                        AnalyticsValue.Bool(
                            currentModelId != null,
                        ),
                    )
                    if (currentModelId != null)
                        put(
                            AnalyticsParameter.modelId,
                            AnalyticsValue.String(
                                currentModelId,
                            ),
                        )
                },
            )

        fun subscription(
            type: SubscriptionType?,
        ): AnalyticsParameters =
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.subscriptionType to
                        AnalyticsValue.String(
                            type?.name ?: "none",
                        ),
                ),
            )

        fun onboardingPage(
            index: Int,
        ): AnalyticsParameters =
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.source to
                        AnalyticsValue.String(
                            (index + 1).toString(),
                        ),
                ),
            )

        fun document(
            url: String,
        ): AnalyticsParameters =
            AnalyticsParameters(
                mapOf(
                    AnalyticsParameter.document to
                        AnalyticsValue.String(
                            AnalyticsDocument.from(
                                    url,
                                )
                                .rawValue,
                        ),
                ),
            )
    }
}
