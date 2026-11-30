package com.medical.doglyad.ai.module.subscriptionpaywall

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionPaywallFooterLoadingView() {
    val theme = DTheme.current
    Column(
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s12,
            ),
    ) {
        Box(
            Modifier.padding(
                horizontal = theme.size.s8,
            ),
        ) {
            DShimmerTextLines(
                lineHeight = theme.size.s16,
                lineWidths =
                    listOf(
                        .94f,
                        .86f,
                        .98f,
                        .78f,
                        .56f,
                    ),
            )
        }
        Box(
            Modifier.padding(
                horizontal = theme.size.s8,
                vertical = theme.size.s12,
            ),
        ) {
            DShimmerTextLines(
                lineHeight = theme.size.s18,
                lineWidths =
                    listOf(
                        .48f,
                    ),
            )
        }
    }
}
