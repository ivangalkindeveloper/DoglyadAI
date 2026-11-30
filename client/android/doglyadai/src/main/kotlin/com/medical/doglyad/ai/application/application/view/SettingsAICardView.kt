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
fun SettingsAICardView(
    settings: SettingsAI,
    onTap: () -> Unit,
    isDisabled: Boolean = false,
) {
    val theme = DTheme.current
    val l10n = LocalL10N.current
    Column(
        Modifier.padding(
            bottom = theme.size.s16,
        ),
    ) {
        DText(
            l10n[L10NKey.settingsAICardTitleLabel],
            theme.typography.textSmall,
            theme.color.grayscalePlacehold,
            modifier =
                Modifier.padding(
                        horizontal = theme.size.s8,
                    )
                    .padding(
                        bottom = theme.size.s8,
                    ),
        )
        DCard(
            onTap,
            content = {
                Column(
                    Modifier.fillMaxWidth(),
                    verticalArrangement =
                        Arrangement.spacedBy(
                            theme.size.s4,
                        ),
                ) {
                    SettingsAIMarkdownRowView(
                        settings.isMarkdown,
                        isDisabled,
                    )
                    NeuralModelValueRowView(
                        l10n[
                            L10NKey
                                .settingsAICardTemperatureLabel],
                        String.format(
                            java.util.Locale.ROOT,
                            "%.2f",
                            settings.temperature ?: 0.0,
                        ),
                    )
                    NeuralModelValueRowView(
                        l10n[
                            L10NKey
                                .settingsAICardMaxTokensLabel],
                        (settings.maxTokens ?: 0).toString(),
                    )
                }
            },
            isDisabled = isDisabled,
        )
    }
}
