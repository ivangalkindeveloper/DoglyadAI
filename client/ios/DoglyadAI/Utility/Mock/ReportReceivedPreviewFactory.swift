#if DEBUG
    import Combine
    import DoglyadAIUI
    import Foundation

    @MainActor
    enum ReportReceivedPreviewFactory {
        enum Scenario: Hashable {
            case waitingForFirstToken, firstToken, streamingDescription, streamingConclusion
            case completed, completedWithRemarks, fromReportDetail
            case withoutEmail, emailOffered, emailUnavailable, sendingEmail, deliveryFailed
            case interruptedWithoutText, interrupted, failedWithoutText, failed, cancelled
        }

        static func makeViewModel(
            scenario: Scenario,
            container: DependencyContainer,
            messager: DMessager,
            router: DRouter,
        ) -> ReportReceivedViewModel {
            let report = makeReport(
                scenario: scenario,
            )
            let availability: SubscriptionFeatureAvailability = switch scenario {
            case .emailOffered: .offered
            case .emailUnavailable: .unavailable
            default: .available
            }
            let status = SubscriptionStatus(
                planId: scenario == .emailOffered ? "base_monthly" : "pro_monthly",
                type: scenario == .emailOffered ? .base : .pro,
                entitlement: SubscriptionEntitlement(
                    requestCountPerDay: 20,
                    formCompletionViaMicrophone: .available,
                    sendingReportByEmail: availability,
                    settingsAI: .available,
                ),
                availableCountPerDay: 17,
            )
            let model = ReportReceivedViewModel(
                container: container,
                messager: messager,
                router: router,
                arguments: ReportReceivedArguments(
                    isReportNavigationAvailable: scenario != .fromReportDetail,
                    report: report,
                ),
                getSubscriptionStatus: {
                    status
                },
                observeSubscriptionStatus: { _ in
                    AnyCancellable {}
                },
                onSubscriptionStatusUpdated: { _ in },
                getSettingsAI: {
                    container.initialSettingsAI
                },
                onRefreshSubscriptionStatus: {},
                getUserEmail: {
                    scenario == .withoutEmail ? nil : "doctor.with.long.address@example.com"
                },
                currentReport: {
                    $0
                },
                observeReports: { _ in
                    AnyCancellable {}
                },
                retryGeneration: {
                    $0
                },
            )
            switch scenario {
            case .sendingEmail:
                model.preparePreview(
                    state: ReportReceivedLoadingState(
                        report: report,
                    ),
                )
            case .deliveryFailed:
                model.preparePreview(
                    state: ReportReceivedDeliveryErrorState(
                        report: report,
                        error: URLError(
                            .notConnectedToInternet,
                        ),
                    ),
                )
            default:
                model.preparePreview(
                    state: model.state,
                )
            }
            return model
        }

        private static func makeReport(
            scenario: Scenario,
        ) -> UltrasoundExaminationReport {
            let status: UltrasoundReportGenerationStatus
            let description: String
            let conclusion: String
            var recommendations: String?
            var descriptionRemarks: String?
            switch scenario {
            case .waitingForFirstToken:
                status = .generating
                description = ""
                conclusion = ""
            case .firstToken:
                status = .generating
                description = "Щ"
                conclusion = ""
            case .streamingDescription:
                status = .generating
                description = "Щитовидная железа расположена обычно. Контуры ровные, чёткие. Правая доля: 45 × 16"
                conclusion = ""
            case .streamingConclusion:
                status = .generating
                description = UltrasoundExaminationReportPreviewFactory.description
                conclusion = "Ультразвуковых признаков структурных"
            case .interruptedWithoutText, .failedWithoutText:
                status = scenario == .interruptedWithoutText ? .interrupted : .failed
                description = ""
                conclusion = ""
            case .interrupted, .failed, .cancelled:
                status = switch scenario {
                case .interrupted: .interrupted
                case .cancelled: .cancelled
                default: .failed
                }
                description = Array(
                    repeating: UltrasoundExaminationReportPreviewFactory.description,
                    count: 4,
                ).joined(
                    separator: "\n\n",
                )
                conclusion = "Ультразвуковых признаков"
            case .completedWithRemarks:
                status = .completed
                description = UltrasoundExaminationReportPreviewFactory.description
                conclusion = UltrasoundExaminationReportPreviewFactory.conclusion
                recommendations = "Сопоставить результат с жалобами и данными предыдущих исследований."
                descriptionRemarks = "В исходном описании отсутствуют сведения о регионарных лимфатических узлах."
            default:
                status = .completed
                description = UltrasoundExaminationReportPreviewFactory.description
                conclusion = UltrasoundExaminationReportPreviewFactory.conclusion
            }
            return UltrasoundExaminationReportPreviewFactory.makeReport(
                modelReport: UltrasoundExaminationModelReport(
                    date: Date(),
                    modelId: "google/medgemma-2-E4B-it",
                    description: description,
                    conclusion: conclusion,
                    recommendations: recommendations,
                    descriptionRemarks: descriptionRemarks,
                    generation: UltrasoundReportGeneration(
                        status: status,
                    ),
                ),
            )
        }
    }
#endif
