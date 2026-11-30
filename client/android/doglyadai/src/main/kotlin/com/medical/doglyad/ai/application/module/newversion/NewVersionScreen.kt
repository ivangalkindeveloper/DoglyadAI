package com.medical.doglyad.ai.module.newversion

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
fun NewVersionScreen(
    arguments: NewVersionArguments,
) {
    val container = com.medical.doglyad.ai.core.LocalDependencyContainer.current
    val router = com.medical.doglyad.ai.application.router.LocalDRouter.current
    val subscriptionViewModel =
        com.medical.doglyad.ai.application.viewmodel.subscription.LocalSubscriptionRootViewModel
            .current
    val context = androidx.compose.ui.platform.LocalContext.current
    val actions =
        remember(
            context,
        ) {
            com.medical.doglyad.ai.utility
                .ClientPlatformActions(
                    context,
                )
        }
    val viewModel: NewVersionViewModel =
        viewModel(
            key = "NewVersion." + "default",
        ) {
            NewVersionViewModel(
                openURL = actions::open,
                storeFactory =
                    com.medical.doglyad.ai.utility.store
                        .StoreFactory(
                            context,
                        ),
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
    NewVersionScreenView(
        viewModel,
    )
}
