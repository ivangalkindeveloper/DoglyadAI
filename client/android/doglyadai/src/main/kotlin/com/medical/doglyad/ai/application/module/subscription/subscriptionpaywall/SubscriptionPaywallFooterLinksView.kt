package com.medical.doglyad.ai.module.subscriptionpaywall

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionPaywallFooterLinksView() {
    val theme = DTheme.current
    val viewModel = LocalSubscriptionPaywallViewModel.current
    Column(
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s12,
            ),
    ) {
        DText(
            viewModel.legalAttributedText(
                theme,
            ),
            font = theme.typography.textSmall,
            color = theme.color.grayscalePlacehold,
            modifier =
                Modifier.padding(
                    horizontal = theme.size.s8,
                ),
        )
        DButton(
            title =
                viewModel.l10n[
                        L10NKey
                            .subscriptionPaywallRestoreButton],
            action = viewModel::onTapRestore,
            isDisabled = viewModel.isRestoreDisabled,
            style = DButtonStyleType.primaryText,
            accessibilityIdentifier = "paywall.restore",
        )
    }
}
