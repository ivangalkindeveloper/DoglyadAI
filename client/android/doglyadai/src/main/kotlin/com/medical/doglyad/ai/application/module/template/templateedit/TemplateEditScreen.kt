package com.medical.doglyad.ai.module.templateedit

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
fun TemplateEditScreen(
    arguments: TemplateEditArguments,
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
    val viewModel: TemplateEditViewModel =
        viewModel(
            key = "TemplateEdit." + arguments.templateId,
        ) {
            TemplateEditViewModel(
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
                onSaveTemplate = { template ->
                    ultrasoundViewModel.saveTemplate(
                        template,
                    ) {
                        arguments.onTemplatesChanged?.invoke()
                    }
                },
                onDeleteTemplate = { id ->
                    ultrasoundViewModel.deleteTemplate(
                        id,
                    ) {
                        arguments.onTemplatesChanged?.invoke()
                    }
                },
            )
        }
    DisposableEffect(
        viewModel,
    ) {
        viewModel.onAppear()
        onDispose { viewModel.onDisappear() }
    }
    TemplateEditScreenView(
        viewModel,
    )
}
