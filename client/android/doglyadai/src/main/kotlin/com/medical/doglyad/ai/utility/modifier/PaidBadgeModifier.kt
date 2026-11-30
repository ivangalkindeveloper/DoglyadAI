package com.medical.doglyad.ai.utility.modifier

import androidx.compose.runtime.Composable
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.SubscriptionFeatureAvailability
import com.medical.doglyad.ai.ui.DBadge

@Composable
fun PaidBadgeModifier(
    availability: SubscriptionFeatureAvailability,
    content: @Composable () -> Unit,
) {
    when (availability) {
        SubscriptionFeatureAvailability.unavailable -> Unit
        SubscriptionFeatureAvailability.offered ->
            DBadge(
                LocalL10N.current[
                        L10NKey.subscriptionProLabel],
                isShimmering = true,
                content = content,
            )
        SubscriptionFeatureAvailability.available -> content()
    }
}
