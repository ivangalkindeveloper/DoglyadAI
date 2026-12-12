package com.medical.doglyad.ai.utility.mock

import android.content.Context
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.history.*
import java.time.LocalDate
import java.time.ZoneId

class HistoryPreviewFactory
constructor(
    context: Context,
) {
    private val factory =
        ModulePreviewFactory(
            context,
        )

    enum class Scenario {
        empty,
        failed,
        singleReport,
        groupedReports,
        nextPageFailed,
    }

    fun makeContainer() = factory.makeContainer()

    fun makeViewModel(
        scenario: Scenario,
    ): HistoryViewModel {
        val model =
            HistoryViewModel(
                container = factory.container,
                router = factory.router,
                messager = factory.messager,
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
                observeReports = factory.observeReports,
            )
        when (scenario) {
            Scenario.empty ->
                model.configurePreview(
                    HistoryEmptyState(),
                    emptyList(),
                )
            Scenario.failed ->
                model.configurePreview(
                    HistoryErrorState(
                        java.io.IOException(
                            "preview",
                        ),
                    ),
                    emptyList(),
                )
            Scenario.singleReport ->
                model.configurePreview(
                    HistoryContentState(),
                    listOf(
                        UltrasoundExaminationReportPreviewFactory
                            .makeReport(),
                    ),
                )
            Scenario.groupedReports ->
                model.configurePreview(
                    HistoryContentState(),
                    makeReports(),
                )
            Scenario.nextPageFailed ->
                model.configurePreview(
                    HistoryErrorState(
                        java.io.IOException(
                            "preview",
                        ),
                    ),
                    listOf(
                        UltrasoundExaminationReportPreviewFactory
                            .makeReport(),
                    ),
                    model.pageSize,
                )
        }
        return model
    }

    private fun makeReports(): List<UltrasoundExaminationReport> {
        val today = LocalDate.now()
        val statuses =
            listOf(
                UltrasoundReportGenerationStatus.completed,
                UltrasoundReportGenerationStatus.generating,
                UltrasoundReportGenerationStatus.interrupted,
                UltrasoundReportGenerationStatus.failed,
                UltrasoundReportGenerationStatus.cancelled,
            )
        return listOf(
                0,
                0,
                -1,
                -7,
                -370,
            )
            .mapIndexed { index, day ->
                val date =
                    today
                        .plusDays(
                            day.toLong(),
                        )
                        .atStartOfDay(
                            ZoneId.systemDefault(),
                        )
                        .toInstant()
                UltrasoundExaminationReportPreviewFactory
                    .makeReport(
                        date,
                        if (index == 1) "Тестовый пациент с длинными фамилией, именем и отчеством"
                        else
                            "Тестовый пациент №${index + 1}",
                        isPhotosIncluded = index % 2 == 0,
                        modelReport =
                            UltrasoundExaminationModelReport(
                                date = date.toString(),
                                modelId =
                                    "google/medgemma-2-E4B-it",
                                description =
                                    UltrasoundExaminationReportPreviewFactory
                                        .description,
                                conclusion = "",
                                generation =
                                    UltrasoundReportGeneration(
                                        status =
                                            statuses[index],
                                    ),
                            ),
                    )
            }
    }
}
