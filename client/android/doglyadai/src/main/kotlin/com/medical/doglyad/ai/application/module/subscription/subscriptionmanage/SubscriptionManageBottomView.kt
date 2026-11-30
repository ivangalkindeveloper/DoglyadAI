package com.medical.doglyad.ai.module.subscriptionmanage

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionManageBottomView() {
    val viewModel = LocalSubscriptionManageViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    when (state) {
        is SubscriptionManageErrorState ->
            Box(
                Modifier.padding(
                    DTheme.current.size.s16,
                ),
            ) {
                DButton(
                    title =
                        viewModel.l10n[L10NKey.buttonRetry],
                    action = viewModel::onTapRetry,
                    accessibilityIdentifier =
                        "subscriptionManage.retry",
                )
            }
        else -> Unit
    }
}
