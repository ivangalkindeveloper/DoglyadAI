package com.medical.doglyad.ai.module.storage

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun StorageScreen(
    arguments: StorageArguments,
) {
    val context = androidx.compose.ui.platform.LocalContext.current.applicationContext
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
    val viewModel: StorageViewModel =
        viewModel(
            key = "Storage.default",
        ) {
            StorageViewModel(
                container = container,
                speechModel =
                    com.medical.doglyad.ai.speech.DSpeechWhisperKitModel
                        .shared(
                            context,
                        ),
                router = router,
                messager = messager,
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
                onClinicalDataCleared =
                    ultrasoundViewModel::
                        onClinicalDataCleared,
            )
        }
    DisposableEffect(
        viewModel,
    ) {
        viewModel.onAppear()
        onDispose { viewModel.onDisappear() }
    }
    StorageScreenView(
        viewModel,
    )
}
