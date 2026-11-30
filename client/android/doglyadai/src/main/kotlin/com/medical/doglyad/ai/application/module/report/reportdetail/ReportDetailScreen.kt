package com.medical.doglyad.ai.module.reportdetail

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.router.*
import com.medical.doglyad.ai.application.viewmodel.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import io.ivangalkindeveloper.router.*
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.*

@Composable
fun ReportDetailScreen(
    arguments: ReportDetailArguments,
) {
    val container = com.medical.doglyad.ai.core.LocalDependencyContainer.current
    val router = com.medical.doglyad.ai.application.router.LocalDRouter.current
    val messager =
        requireNotNull(
            com.medical.doglyad.ai.ui.LocalDMessager.current,
        )
    val subscriptionViewModel =
        com.medical.doglyad.ai.application.viewmodel.subscription.LocalSubscriptionRootViewModel
            .current
    val ultrasoundViewModel =
        com.medical.doglyad.ai.application.viewmodel.ultrasound.LocalUltrasoundRootViewModel.current
    val viewModel: ReportDetailViewModel =
        viewModel(
            key = "ReportDetail." + arguments.report.id,
        ) {
            ReportDetailViewModel(
                container = container,
                router = router,
                messager = messager,
                getSettingsAI =
                    subscriptionViewModel::resolveSettingsAI,
                getNeuralModel = {
                    ultrasoundViewModel.neuralModel
                },
                onNeuralModelSelected =
                    ultrasoundViewModel::saveNeuralModel,
                getSubscriptionStatus = {
                    subscriptionViewModel.status
                },
                observeSubscriptionStatus =
                    subscriptionViewModel::observeStatus,
                onSubscriptionStatusUpdated =
                    subscriptionViewModel::update,
                onRefreshSubscriptionStatus =
                    subscriptionViewModel::refreshStatus,
                observeExaminationChanges =
                    ultrasoundViewModel::observeChanges,
                getSelectedTemplate = {
                    ultrasoundViewModel.template
                },
                onStartReportGeneration =
                    ultrasoundViewModel.reportGenerations::
                        start,
                currentReport =
                    ultrasoundViewModel.reportGenerations::
                        current,
                observeReports =
                    ultrasoundViewModel.reportGenerations::
                        observe,
                initialReport = arguments.report,
            )
        }
    DisposableEffect(
        viewModel,
    ) {
        viewModel.onAppear()
        onDispose { viewModel.onDisappear() }
    }
    ReportDetailScreenView(
        viewModel,
    )
}
