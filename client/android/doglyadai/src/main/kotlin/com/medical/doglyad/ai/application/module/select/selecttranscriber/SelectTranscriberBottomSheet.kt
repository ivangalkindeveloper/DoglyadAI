package com.medical.doglyad.ai.module.selecttranscriber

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
fun SelectTranscriberBottomSheet(
    arguments: SelectTranscriberArguments,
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
    val context = androidx.compose.ui.platform.LocalContext.current.applicationContext
    val viewModel: SelectTranscriberViewModel =
        viewModel(
            key = "SelectTranscriber." + "default",
        ) {
            SelectTranscriberViewModel(
                arguments = arguments,
                getAvailableAndroidEngine = {
                    com.medical.doglyad.ai.speech.DSpeechFactory
                        .availableAndroidEngine(
                            context,
                            container.l10n.locale,
                        )
                },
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
    androidx.lifecycle.compose.LifecycleEventEffect(
        androidx.lifecycle.Lifecycle.Event.ON_RESUME,
    ) {
        viewModel.onApplicationDidBecomeActive()
    }
    SelectTranscriberBottomSheetView(
        viewModel,
    )
}
