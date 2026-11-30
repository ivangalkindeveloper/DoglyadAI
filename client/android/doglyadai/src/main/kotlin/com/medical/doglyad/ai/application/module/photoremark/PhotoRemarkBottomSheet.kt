package com.medical.doglyad.ai.module.photoremark

import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel

@Composable
fun PhotoRemarkBottomSheet(
    arguments: PhotoRemarkArguments,
) {
    val container = com.medical.doglyad.ai.core.LocalDependencyContainer.current
    val router = com.medical.doglyad.ai.application.router.LocalDRouter.current
    val subscriptionViewModel =
        com.medical.doglyad.ai.application.viewmodel.subscription.LocalSubscriptionRootViewModel
            .current
    val viewModel: PhotoRemarkViewModel = viewModel {
        PhotoRemarkViewModel(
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
        )
    }
    DisposableEffect(
        viewModel,
    ) {
        viewModel.onAppear()
        onDispose { viewModel.onDisappear() }
    }
    PhotoRemarkBottomSheetView(
        viewModel,
    )
}
