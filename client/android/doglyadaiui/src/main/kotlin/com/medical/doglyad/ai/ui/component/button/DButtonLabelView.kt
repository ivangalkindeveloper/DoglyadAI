package com.medical.doglyad.ai.ui

import androidx.annotation.DrawableRes
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

@Composable
internal fun DButtonLabelView(
    @DrawableRes image: Int?,
    title: String?,
    truncatingTitleSuffix: String?,
    color: Color,
) {
    val theme = DTheme.current
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center,
    ) {
        if (image != null) {
            DIcon(
                image,
                color,
                theme.size.s20,
            )
            if (title != null || truncatingTitleSuffix != null)
                Spacer(
                    Modifier.width(
                        theme.size.s10,
                    ),
                )
        }
        if (title != null)
            DText(
                title,
                font = theme.typography.linkSmall,
                color = color,
                alignment = TextAlign.Center,
                maxLines =
                    if (truncatingTitleSuffix == null) 2
                    else 1,
            )
        if (truncatingTitleSuffix != null) {
            if (title != null)
                Spacer(
                    Modifier.width(
                        theme.size.s4,
                    ),
                )
            DText(
                truncatingTitleSuffix,
                font = theme.typography.linkSmall,
                color = color,
                maxLines = 1,
                overflow = TextOverflow.MiddleEllipsis,
            )
        }
    }
}
