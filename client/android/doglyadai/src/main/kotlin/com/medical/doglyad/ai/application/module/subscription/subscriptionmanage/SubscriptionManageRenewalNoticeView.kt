package com.medical.doglyad.ai.module.subscriptionmanage

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionManageRenewalNoticeView(
    status: SubscriptionStatus?,
) {
    val theme = DTheme.current
    when (status?.source) {
        SubscriptionSource.robokassa ->
            if (!status.isAutoRenewing)
                DText(
                    LocalL10N.current[
                            L10NKey
                                .subscriptionManageRenewalAuthorizationDescription],
                    font = theme.typography.textXSmall,
                    color = theme.color.grayscalePlacehold,
                    modifier =
                        Modifier.padding(
                                horizontal = theme.size.s8,
                            )
                            .padding(
                                bottom = theme.size.s8,
                            ),
                )
        SubscriptionSource.apple,
        null -> Unit
    }
}
