package com.medical.doglyad.ai.ui

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.toggleable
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
fun DCheckbox(
    isChecked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    isDisabled: Boolean = false,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val theme = DTheme.current
    val fill by
        animateColorAsState(
            if (isChecked) theme.color.primaryDefault
            else Color.Transparent,
        )
    Box(
        Modifier.size(
                theme.size.s24,
            )
            .clip(
                RoundedCornerShape(
                    theme.size.s4,
                ),
            )
            .background(
                fill,
            )
            .border(
                1.5.dp,
                if (isChecked) theme.color.primaryDefault
                else theme.color.grayscalePlacehold,
                RoundedCornerShape(
                    theme.size.s4,
                ),
            )
            .toggleable(
                isChecked,
                enabled = !isDisabled,
                role = Role.Checkbox,
                onValueChange = onCheckedChange,
            )
            .dAccessibility(
                accessibilityElement,
                accessibilityIdentifier,
            ),
        contentAlignment = Alignment.Center,
    ) {
        if (isChecked)
            DIcon(
                R.drawable.check,
                theme.color.grayscaleBackground,
                theme.size.s10,
            )
    }
}
