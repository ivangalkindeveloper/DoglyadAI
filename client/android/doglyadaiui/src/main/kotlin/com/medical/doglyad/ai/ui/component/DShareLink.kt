package com.medical.doglyad.ai.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.*
import androidx.compose.ui.graphics.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.*
import androidx.compose.ui.unit.*

@Composable
fun DShareLink(
    item: String,
    content: @Composable () -> Unit,
    isDisabled: Boolean = false,
    accessibilityElement: DAccessibilityChildBehavior? =
        null,
    accessibilityIdentifier: String? = null,
) {
    val context = LocalContext.current
    DCard(
        action = {
            context.startActivity(
                android.content.Intent.createChooser(
                    android.content
                        .Intent(
                            android.content.Intent
                                .ACTION_SEND,
                        )
                        .apply {
                            type = "text/plain"
                            putExtra(
                                android.content.Intent
                                    .EXTRA_TEXT,
                                item,
                            )
                        },
                    null,
                ),
            )
        },
        content = content,
        isDisabled = isDisabled,
        accessibilityElement = accessibilityElement,
        accessibilityIdentifier = accessibilityIdentifier,
    )
}
