package com.medical.doglyad.ai.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalAccessibilityManager
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.testTagsAsResourceId
import androidx.compose.ui.window.Popup
import kotlinx.coroutines.delay

@Composable
fun DMessageView(
    messager: DMessager,
    isPersistent: Boolean = LocalDMessagePersistence.current,
) {
    val message by messager.message.collectAsState()
    val timeoutMillis =
        LocalAccessibilityManager.current
            ?.calculateRecommendedTimeoutMillis(
                originalTimeoutMillis = 2000L,
                containsIcons = true,
                containsText = true,
                containsControls = true,
            ) ?: 2000L
    LaunchedEffect(
        message,
        isPersistent,
        timeoutMillis,
    ) {
        if (message != null && !isPersistent) {
            delay(
                timeoutMillis,
            )
            if (messager.message.value == message) messager.hide()
        }
    }
    message?.let { value ->
        Popup(
            popupPositionProvider =
                remember { DMessagePopupPositionProvider() },
        ) {
            Box(
                Modifier.statusBarsPadding()
                    .padding(
                        top = DTheme.current.size.s4,
                        start = DTheme.current.size.s16,
                        end = DTheme.current.size.s16,
                    )
                    .semantics { testTagsAsResourceId = true }
                    .testTag(
                        "message.${value.type}",
                    )
                    .clickable { messager.hide() },
            ) {
                DMessageCard(
                    value.type,
                    value.title,
                    value.description,
                )
            }
        }
    }
}
