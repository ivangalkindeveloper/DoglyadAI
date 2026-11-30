package com.medical.doglyad.ai.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

@Composable
internal fun DPhotoCardBadgeView(
    badge: DPhotoCardConfiguration.Badge,
    isDisabled: Boolean = false,
) {
    val theme = DTheme.current
    when (badge) {
        is DPhotoCardConfiguration.Badge.Delete ->
            DCloseButton(
                DCloseButtonStyle.destructive,
                badge.action,
                isDisabled,
            )
        DPhotoCardConfiguration.Badge.Warning ->
            DIconBadge(
                R.drawable.alert,
                theme.color.warningDefaultStrong,
                theme.color.warningDefault,
            )
    }
}
