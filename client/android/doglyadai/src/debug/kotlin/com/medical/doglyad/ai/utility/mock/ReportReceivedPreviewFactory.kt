package com.medical.doglyad.ai.utility.mock

import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.reportreceived.*

object ReportReceivedPreviewFactory {
    enum class Scenario {
        waitingForFirstToken,
        firstToken,
        streamingDescription,
        streamingConclusion,
        completed,
        completedWithRemarks,
        fromReportDetail,
        withoutEmail,
        emailOffered,
        emailUnavailable,
        sendingEmail,
        deliveryFailed,
        interruptedWithoutText,
        interrupted,
        failedWithoutText,
        failed,
        cancelled,
    }

    fun makeViewModel(
        scenario: Scenario,
        factory: ModulePreviewFactory,
    ): ReportReceivedViewModel {
        val report =
            makeReport(
                scenario,
            )
        val availability =
            when (scenario) {
                Scenario.emailOffered -> SubscriptionFeatureAvailability.offered
                Scenario.emailUnavailable -> SubscriptionFeatureAvailability.unavailable
                else -> SubscriptionFeatureAvailability.available
            }
        val model =
            ReportReceivedViewModel(
                arguments =
                    ReportReceivedArguments(
                        report = report,
                        isReportNavigationAvailable =
                            scenario !=
                                Scenario.fromReportDetail,
                    ),
                container = factory.container,
                router = factory.router,
                getSettingsAI = factory.getSettingsAI,
                getSubscriptionStatus =
                    factory.getSubscriptionStatus,
                observeSubscriptionStatus =
                    factory.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    factory.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    factory.onRefreshSubscriptionStatus,
                currentReport = factory.currentReport,
                messager = factory.messager,
                observeReports = factory.observeReports,
                getUserEmail = {
                    factory.getUserSettings().email
                },
                retryGeneration =
                    factory.onRetryReportGeneration,
            )
        model.onSubscriptionChanged(
            SubscriptionStatus(
                planId =
                    if (scenario == Scenario.emailOffered) "base_monthly"
                    else "pro_monthly",
                type =
                    if (scenario == Scenario.emailOffered) SubscriptionType.base
                    else SubscriptionType.pro,
                entitlement =
                    SubscriptionEntitlement(
                        20,
                        SubscriptionFeatureAvailability
                            .available,
                        availability,
                        SubscriptionFeatureAvailability
                            .available,
                    ),
                availableCountPerDay = 17,
            ),
        )
        model.preparePreview(
            when (scenario) {
                Scenario.sendingEmail ->
                    ReportReceivedLoadingState(
                        report,
                    )
                Scenario.deliveryFailed ->
                    ReportReceivedDeliveryErrorState(
                        report,
                        java.io.IOException(
                            "Offline preview",
                        ),
                    )
                else ->
                    ReportReceivedContentState(
                        report,
                    )
            },
        )
        return model
    }

    private fun makeReport(
        scenario: Scenario,
    ): UltrasoundExaminationReport {
        val status =
            when (scenario) {
                Scenario.waitingForFirstToken,
                Scenario.firstToken,
                Scenario.streamingDescription,
                Scenario.streamingConclusion -> UltrasoundReportGenerationStatus.generating
                Scenario.interruptedWithoutText,
                Scenario.interrupted -> UltrasoundReportGenerationStatus.interrupted
                Scenario.failedWithoutText,
                Scenario.failed -> UltrasoundReportGenerationStatus.failed
                Scenario.cancelled -> UltrasoundReportGenerationStatus.cancelled
                else -> UltrasoundReportGenerationStatus.completed
            }
        val description =
            when (scenario) {
                Scenario.waitingForFirstToken,
                Scenario.interruptedWithoutText,
                Scenario.failedWithoutText -> ""
                Scenario.firstToken -> "Щ"
                Scenario.streamingDescription ->
                    "Щитовидная железа расположена обычно. Контуры ровные, чёткие. Правая доля: 45 × 16"
                Scenario.interrupted,
                Scenario.failed,
                Scenario.cancelled ->
                    List(
                            4,
                        ) {
                            UltrasoundExaminationReportPreviewFactory.description
                        }
                        .joinToString(
                            "\n\n",
                        )
                else -> UltrasoundExaminationReportPreviewFactory.description
            }
        val conclusion =
            when (scenario) {
                Scenario.waitingForFirstToken,
                Scenario.firstToken,
                Scenario.streamingDescription,
                Scenario.interruptedWithoutText,
                Scenario.failedWithoutText -> ""
                Scenario.streamingConclusion -> "Ультразвуковых признаков структурных"
                Scenario.interrupted,
                Scenario.failed,
                Scenario.cancelled -> "Ультразвуковых признаков"
                else -> UltrasoundExaminationReportPreviewFactory.conclusion
            }
        return UltrasoundExaminationReportPreviewFactory
            .makeReport(
                modelReport =
                    UltrasoundExaminationModelReport(
                        date = "2026-11-17T12:00:00Z",
                        modelId = "google/medgemma-2-E4B-it",
                        description = description,
                        conclusion = conclusion,
                        recommendations =
                            if (scenario == Scenario.completedWithRemarks)
                                "Сопоставить результат с жалобами и данными предыдущих исследований."
                            else null,
                        descriptionRemarks =
                            if (scenario == Scenario.completedWithRemarks)
                                "В исходном описании отсутствуют сведения о регионарных лимфатических узлах."
                            else null,
                        generation =
                            UltrasoundReportGeneration(
                                status = status,
                            ),
                    ),
            )
    }
}
