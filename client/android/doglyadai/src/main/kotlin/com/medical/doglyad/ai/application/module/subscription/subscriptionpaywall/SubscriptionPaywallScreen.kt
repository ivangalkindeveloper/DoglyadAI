package com.medical.doglyad.ai.module.subscriptionpaywall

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
fun SubscriptionPaywallScreen(
    arguments: SubscriptionPaywallArguments,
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
    val viewModel: SubscriptionPaywallViewModel =
        viewModel(
            key = "SubscriptionPaywall." + "default",
        ) {
            SubscriptionPaywallViewModel(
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
                purchase = subscriptionViewModel::purchase,
                restorePurchases =
                    subscriptionViewModel::restorePurchases,
                checkPurchase =
                    subscriptionViewModel::checkPurchase,
            )
        }
    DisposableEffect(
        viewModel,
    ) {
        viewModel.onAppear()
        onDispose { viewModel.onDisappear() }
    }
    SubscriptionPaywallScreenView(
        viewModel,
    )
}
