package com.medical.doglyad.ai.module.scan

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
fun ScanScreen(
    arguments: ScanArguments,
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
    val context = androidx.compose.ui.platform.LocalContext.current.applicationContext
    val viewModel: ScanViewModel =
        viewModel(
            key = "Scan." + "default",
        ) {
            ScanViewModel(
                context = context,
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
                onTemplateSelected =
                    ultrasoundViewModel::selectTemplate,
                onStartReportGeneration = { request ->
                    ultrasoundViewModel.reportGenerations
                        .start(
                            request,
                            null,
                        )
                },
                onTemplateReset =
                    ultrasoundViewModel::resetTemplate,
            )
        }
    val lifecycleOwner = androidx.lifecycle.compose.LocalLifecycleOwner.current
    DisposableEffect(
        viewModel,
        lifecycleOwner,
    ) {
        viewModel.onAppear()
        viewModel.onResume()
        val observer =
            androidx.lifecycle.LifecycleEventObserver { _, event ->
                when (event) {
                    androidx.lifecycle.Lifecycle.Event.ON_RESUME -> viewModel.onResume()
                    androidx.lifecycle.Lifecycle.Event.ON_STOP -> viewModel.onBackground()
                    else -> Unit
                }
            }
        lifecycleOwner.lifecycle.addObserver(
            observer,
        )
        onDispose {
            lifecycleOwner.lifecycle.removeObserver(
                observer,
            )
            viewModel.onDisappear()
        }
    }
    ScanScreenView(
        viewModel,
    )
}
