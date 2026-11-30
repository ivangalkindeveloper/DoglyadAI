package com.medical.doglyad.ai.module.subscriptionmanage

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionManageEmptyCardView(
    state: SubscriptionManageInactiveState,
) {
    val theme = DTheme.current
    val l10n = LocalL10N.current
    Box {
        DCardBackground(
            theme.size.s24,
            theme.color.grayscaleBackground,
            modifier = Modifier.matchParentSize(),
        )
        Column(
            Modifier.fillMaxWidth()
                .padding(
                    theme.size.s16,
                ),
            verticalArrangement =
                Arrangement.spacedBy(
                    theme.size.s8,
                ),
        ) {
            DText(
                l10n[L10NKey.subscriptionManageEmptyTitle],
                font = theme.typography.displaySmallBold,
            )
            DText(
                state.notice
                    ?: l10n[
                        L10NKey
                            .subscriptionManageEmptyDescription],
                font = theme.typography.textSmall,
                color = theme.color.grayscalePlacehold,
            )
        }
    }
}
