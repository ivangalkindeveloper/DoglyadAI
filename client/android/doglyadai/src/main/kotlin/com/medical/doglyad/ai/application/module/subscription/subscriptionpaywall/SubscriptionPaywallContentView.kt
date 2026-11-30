package com.medical.doglyad.ai.module.subscriptionpaywall

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionPaywallContentView() {
    val viewModel = LocalSubscriptionPaywallViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val theme = DTheme.current
    Column(
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s8,
            ),
    ) {
        Column(
            verticalArrangement =
                Arrangement.spacedBy(
                    theme.size.s4,
                ),
        ) {
            DText(
                viewModel.l10n[
                        L10NKey.subscriptionPaywallTitle],
                font = theme.typography.displaySmallBold,
                modifier =
                    Modifier.fillMaxWidth()
                        .padding(
                            bottom = theme.size.s8,
                        ),
            )
            DText(
                viewModel.l10n[
                        L10NKey
                            .subscriptionPaywallDescription],
                font = theme.typography.textSmall,
                color = theme.color.grayscalePlacehold,
                modifier =
                    Modifier.fillMaxWidth()
                        .padding(
                            bottom = theme.size.s8,
                        ),
            )
        }
        SubscriptionPaywallStateView(
            state,
        )
    }
}
