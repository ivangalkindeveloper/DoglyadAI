package com.medical.doglyad.ai.module.reportreceived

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
fun ReportReceivedBottomSheet(
    arguments: ReportReceivedArguments,
) {
    val messager =
        requireNotNull(
            com.medical.doglyad.ai.ui.LocalDMessager.current,
        )
    val container = com.medical.doglyad.ai.core.LocalDependencyContainer.current
    val router = com.medical.doglyad.ai.application.router.LocalDRouter.current
    val subscriptionViewModel =
        com.medical.doglyad.ai.application.viewmodel.subscription.LocalSubscriptionRootViewModel
            .current
    val ultrasoundViewModel =
        com.medical.doglyad.ai.application.viewmodel.ultrasound.LocalUltrasoundRootViewModel.current
    val viewModel: ReportReceivedViewModel =
        viewModel(
            key = "ReportReceived." + arguments.report.id,
        ) {
            ReportReceivedViewModel(
                arguments = arguments,
                container = container,
                router = router,
                getSettingsAI =
                    subscriptionViewModel::resolveSettingsAI,
                getSubscriptionStatus = {
                    subscriptionViewModel.status
                },
                observeSubscriptionStatus =
                    subscriptionViewModel::observeStatus,
                onSubscriptionStatusUpdated =
                    subscriptionViewModel::update,
                onRefreshSubscriptionStatus =
                    subscriptionViewModel::refreshStatus,
                currentReport =
                    ultrasoundViewModel.reportGenerations::
                        current,
                messager = messager,
                observeReports =
                    ultrasoundViewModel.reportGenerations::
                        observe,
                getUserEmail = {
                    ultrasoundViewModel.userEmail
                },
                retryGeneration =
                    ultrasoundViewModel.reportGenerations::
                        retry,
            )
        }
    DisposableEffect(
        viewModel,
    ) {
        viewModel.onAppear()
        onDispose { viewModel.onDisappear() }
    }
    ReportReceivedBottomSheetView(
        viewModel,
    )
}
