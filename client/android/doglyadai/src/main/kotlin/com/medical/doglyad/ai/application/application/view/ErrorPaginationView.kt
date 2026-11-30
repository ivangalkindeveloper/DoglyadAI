package com.medical.doglyad.ai.application.view

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.ui.*

@Composable
fun ErrorPaginationView(
    description: String,
    onRetry: () -> Unit,
) {
    val theme = DTheme.current
    val l10n = LocalL10N.current
    Column(
        Modifier.fillMaxWidth()
            .padding(
                vertical = theme.size.s16,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s20,
            ),
    ) {
        DText(
            description,
            theme.typography.textSmall,
            theme.color.grayscalePlacehold,
            TextAlign.Center,
        )
        DButton(
            title = l10n[L10NKey.buttonRetry],
            action = onRetry,
            style = DButtonStyleType.primaryChip,
        )
    }
}
