package com.medical.doglyad.ai.module.scan

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.domain.UltrasoundExaminationDraft
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.utility.mock.ModulePreviewFactory

@Composable
fun ScanPreviewView(
    state: ScanStateInterface,
    isDraftPresent: Boolean = true,
    isPatientPreparedForExamination: Boolean = true,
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
            isDraftPresent,
            isPatientPreparedForExamination,
        ) {
            ScanViewModel(
                    context = context,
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
                    onTemplateSelected =
                        factory.onTemplateSelected,
                    onStartReportGeneration = { request ->
                        factory.onStartReportGeneration(
                            request,
                            null,
                        )
                    },
                    onTemplateReset = {
                        factory.onTemplateSelected(
                            null,
                        )
                    },
                )
                .apply {
                    if (isDraftPresent)
                        applyDraft(
                            UltrasoundExaminationDraft(
                                makeDraftSnapshot()
                                    .copy(
                                        patientName =
                                            "Тестовый пациент",
                                        examinationDescription =
                                            com.medical.doglyad.ai.utility.mock
                                                .UltrasoundExaminationReportPreviewFactory
                                                .description,
                                        isPatientPreparedForExamination =
                                            isPatientPreparedForExamination,
                                    ),
                                factory.photos,
                            ),
                        )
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
                ScanScreenView(
                    model,
                )
                when (state) {
                    is ScanInitializationErrorState,
                    is ScanErrorState ->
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
