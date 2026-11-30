package com.medical.doglyad.ai.module.subscriptionmanage

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionManageStateView(
    state: SubscriptionManageStateInterface,
) {
    when (state) {
        is SubscriptionManageLoadingState -> SubscriptionManageLoadingView()
        is SubscriptionManageSuccessState ->
            SubscriptionManageContentView(
                state,
            )
        is SubscriptionManageErrorState -> Unit
    }
}
