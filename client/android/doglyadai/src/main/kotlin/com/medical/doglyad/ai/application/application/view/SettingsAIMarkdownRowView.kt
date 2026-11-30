package com.medical.doglyad.ai.application.view

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
internal fun SettingsAIMarkdownRowView(
    isMarkdown: Boolean,
    isDisabled: Boolean = false,
) {
    val theme = DTheme.current
    Row(
        horizontalArrangement =
            Arrangement.spacedBy(
                theme.size.s8,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DText(
            LocalL10N.current[
                    L10NKey.settingsAICardMarkdownLabel],
            theme.typography.textXSmall,
            theme.color.grayscalePlacehold,
        )
        DToggle(
            title = "",
            value = isMarkdown,
            onCheckedChanged = null,
            isDisabled = isDisabled,
            visualHeight = theme.size.s12,
        )
    }
}
