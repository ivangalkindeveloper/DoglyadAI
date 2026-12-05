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
fun NeuralModelCardView(
    modelTitle: String,
    availableRequestCount: Int?,
    onTap: () -> Unit,
    isDisabled: Boolean = false,
) {
    val theme = DTheme.current
    val l10n = LocalL10N.current
    Column {
        DText(
            l10n[L10NKey.neuralModelCardTitleLabel],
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
                    NeuralModelValueRowView(
                        l10n[
                            L10NKey
                                .settingsAICardModelLabel],
                        modelTitle,
                    )
                    if (availableRequestCount != null) {
                        NeuralModelValueRowView(
                            l10n[
                                L10NKey
                                    .neuralModelCardAvailableRequestsLabel],
                            availableRequestCount.toString(),
                        )
                    }
                }
            },
            isDisabled = isDisabled,
        )
    }
}
