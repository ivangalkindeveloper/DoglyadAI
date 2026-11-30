package com.medical.doglyad.ai.module.reportdetail

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.*
import java.time.Instant

@Composable
fun ReportDetailPreviewView(
    state: ReportDetailStateInterface,
    isScrollEnd: Boolean = false,
) {
    val context = LocalContext.current
    val factory = remember {
        ModulePreviewFactory(
            context,
        )
    }
    val model =
        remember(
            state,
        ) {
            ReportDetailViewModel(
                    container = factory.container,
                    router = factory.router,
                    messager = factory.messager,
                    getSettingsAI = factory.getSettingsAI,
                    getNeuralModel = factory.getNeuralModel,
                    onNeuralModelSelected =
                        factory.onNeuralModelSelected,
                    getSubscriptionStatus =
                        factory.getSubscriptionStatus,
                    observeSubscriptionStatus =
                        factory.observeSubscriptionStatus,
                    onSubscriptionStatusUpdated =
                        factory.onSubscriptionStatusUpdated,
                    onRefreshSubscriptionStatus =
                        factory.onRefreshSubscriptionStatus,
                    observeExaminationChanges =
                        factory.observeExaminationChanges,
                    getSelectedTemplate =
                        factory.getSelectedTemplate,
                    onStartReportGeneration =
                        factory.onStartReportGeneration,
                    currentReport = factory.currentReport,
                    observeReports = factory.observeReports,
                    initialReport =
                        UltrasoundExaminationReportPreviewFactory
                            .makeReport(
                                date =
                                    Instant.ofEpochSecond(
                                        1793707200,
                                    ),
                                isPhotosIncluded = true,
                            ),
                )
                .apply {
                    preparePreview(
                        state,
                    )
                }
        }
    DThemeWrapperModifier {
        CompositionLocalProvider(
            LocalDPreviewScrollEnd provides isScrollEnd,
        ) {
            Box(
                Modifier.fillMaxSize(),
            ) {
                ReportDetailScreenView(
                    model,
                )
                when (state) {
                    is ReportDetailErrorState ->
                        Box(
                            Modifier.statusBarsPadding()
                                .padding(
                                    DTheme.current.size.s16,
                                ),
                        ) {
                            DMessageCard(
                                DMessageType.error,
                                factory.l10n[
                                        L10NKey
                                            .errorUnknownTitle],
                                factory.l10n[
                                        L10NKey
                                            .errorUnknownDescription],
                            )
                        }
                    else -> Unit
                }
            }
        }
    }
}
