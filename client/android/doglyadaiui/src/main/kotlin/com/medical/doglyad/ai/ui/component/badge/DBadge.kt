package com.medical.doglyad.ai.ui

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
fun DBadge(
    items: List<DBadgeData>,
    content: @Composable () -> Unit,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    Box(
        Modifier.dAccessibility(
            accessibilityElement,
            accessibilityIdentifier,
        ),
    ) {
        content()
        Row(
            Modifier.align(
                    Alignment.TopEnd,
                )
                .offset(
                    x = theme.size.s10,
                    y = -theme.size.s10,
                ),
            horizontalArrangement =
                Arrangement.spacedBy(
                    theme.size.s4,
                ),
        ) {
            items
                .filter { it.isVisible }
                .forEach {
                    DBadgeDataView(
                        it,
                    )
                }
        }
    }
}

@Composable
fun DBadge(
    title: String,
    isVisible: Boolean = true,
    isShimmering: Boolean = false,
    content: @Composable () -> Unit,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    DBadge(
        listOf(
            DBadgeData(
                title,
                isVisible,
                isShimmering,
            ),
        ),
        content,
        accessibilityElement,
        accessibilityIdentifier,
    )
}
