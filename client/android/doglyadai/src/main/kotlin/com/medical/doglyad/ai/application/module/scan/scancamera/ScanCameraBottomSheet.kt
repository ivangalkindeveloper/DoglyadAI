package com.medical.doglyad.ai.module.scancamera

import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun ScanCameraBottomSheet(
    arguments: ScanCameraArguments,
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
    val context = LocalContext.current
    val viewModel: ScanCameraViewModel =
        viewModel(
            key = "ScanCamera.default",
        ) {
            ScanCameraViewModel(
                arguments = arguments,
                container = container,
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
            )
        }
    DisposableEffect(
        viewModel,
    ) {
        viewModel.onAppear()
        onDispose { viewModel.onDisappear() }
    }
    LaunchedEffect(
        viewModel,
    ) {
        viewModel.onCameraAppear()
    }
    ScanCameraBottomSheetView(
        viewModel,
    )
}
