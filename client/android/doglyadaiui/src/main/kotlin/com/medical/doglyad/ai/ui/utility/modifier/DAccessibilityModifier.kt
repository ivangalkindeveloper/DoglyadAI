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

enum class DAccessibilityChildBehavior {
    combine,
    contain,
    ignore,
}

fun Modifier.dAccessibility(
    element: DAccessibilityChildBehavior? = null,
    identifier: String? = null,
    isSelected: Boolean? = null,
): Modifier =
    then(
            if (identifier != null)
                Modifier.testTag(
                    identifier,
                )
            else Modifier,
        )
        .then(
            when (element) {
                DAccessibilityChildBehavior.combine ->
                    Modifier.semantics(
                        mergeDescendants = true,
                    ) {}
                DAccessibilityChildBehavior.ignore -> Modifier.clearAndSetSemantics {}
                DAccessibilityChildBehavior.contain,
                null -> Modifier
            },
        )
        .then(
            if (isSelected != null) Modifier.semantics { selected = isSelected }
            else Modifier,
        )
