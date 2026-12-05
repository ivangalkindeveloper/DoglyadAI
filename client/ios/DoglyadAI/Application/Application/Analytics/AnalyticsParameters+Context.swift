import DoglyadAINeuralModel
import DoglyadAISpeech
import Foundation

extension AnalyticsParameters {
    static func speechToggle(
        recordingStatus: DSpeechRecordingStatus,
    ) -> Self {
        let source = switch recordingStatus {
        case .preparing: "preparing"
        case .recording: "recording"
        case .transcribing: "transcribing"
        case .stopped: "stopped"
        }
        return Self(
            values: [.source: .string(
                source,
            )],
        )
    }

    static func dictationReviewed(
        completion: DSpeechCompletion,
    ) -> Self {
        Self(
            values: [.result: .string(
                completion.rawValue,
            )],
        )
    }

    static func voiceProposalApplied(
        proposals: [DNeuralUltrasoundVoiceFieldProposal],
        source: AnalyticsVoiceProposalSource,
    ) -> Self {
        Self(
            values: [
                .source: .string(
                    source.rawValue,
                ),
                .itemCount: .int(
                    proposals.count,
                ),
                .warningCount: .int(
                    proposals.reduce(
                        0,
                    ) {
                        $0 + $1.warnings.count
                    },
                ),
            ],
        )
    }

    static func voiceProposalsGenerated(
        proposal: DNeuralUltrasoundDictationProposal,
        startedAt: Date,
        completedAt: Date = .now,
    ) -> Self {
        Self(
            values: [
                .itemCount: .int(
                    proposal.proposals.count,
                ),
                .warningCount: .int(
                    proposal.proposals.reduce(
                        0,
                    ) {
                        $0 + $1.warnings.count
                    },
                ),
                .durationMs: .int(
                    Int(
                        completedAt.timeIntervalSince(
                            startedAt,
                        ) * 1000,
                    ),
                ),
            ],
        )
    }

    static func initializationError(
        error: any Error,
    ) -> Self {
        let name = switch error as? InitializationError {
        case .noInternetConnection: "no_internet_connection"
        case .serviceUnavailable: "service_unavailable"
        case .serviceUnavailableFromCountry: "service_unavailable_from_country"
        case .serviceUnavailableFromUnknownCountry: "service_unavailable_from_unknown_country"
        case .newVersion: "new_version"
        case .ultrasoundExaminationTypesEmpty: "examination_types_empty"
        case .ultrasoundExaminationNeuralModelsEmpty: "neural_models_empty"
        case .common: "common"
        case .none: "unknown"
        }
        return Self(
            values: [.error: .string(
                name,
            )],
        )
    }

    static func neuralModelSelection(
        currentModelId: String?,
    ) -> Self {
        var values: [AnalyticsParameter: AnalyticsValue] = [
            .hasCurrentValue: .bool(
                currentModelId != nil,
            ),
        ]
        if let currentModelId {
            values[
                .modelId,
            ] = .string(
                currentModelId,
            )
        }
        return Self(
            values: values,
        )
    }

    static func subscription(
        type: SubscriptionType?,
    ) -> Self {
        Self(
            values: [.subscriptionType: .string(
                type?.rawValue ?? "none",
            )],
        )
    }

    static func onboardingPage(
        index: Int,
    ) -> Self {
        Self(
            values: [.source: .string(
                String(
                    index + 1,
                ),
            )],
        )
    }

    static func document(
        url: URL,
    ) -> Self {
        Self(
            values: [.document: .string(
                AnalyticsDocument(
                    url: url,
                ).rawValue,
            )],
        )
    }
}
