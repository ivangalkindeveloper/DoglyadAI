package com.medical.doglyad.ai.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.unit.*

@Composable
internal fun DScreenBodyView(
    toolbarHeight: Dp,
    bottomHeight: Dp,
    onTap: (() -> Unit)?,
    content: @Composable (Dp, Dp) -> Unit,
) {
    DMaterialSource(
        Modifier.fillMaxSize()
            .then(
                if (onTap != null)
                    Modifier.clickable(
                        indication = null,
                        interactionSource =
                            remember {
                                androidx.compose.foundation.interaction.MutableInteractionSource()
                            },
                        onClick = onTap,
                    )
                else Modifier,
            ),
    ) {
        content(
            toolbarHeight,
            bottomHeight,
        )
    }
}
