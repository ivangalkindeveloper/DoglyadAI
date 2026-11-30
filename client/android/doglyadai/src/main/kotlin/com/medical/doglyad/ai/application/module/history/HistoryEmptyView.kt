package com.medical.doglyad.ai.module.history

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.medical.doglyad.ai.R
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.ui.*

@Composable
fun HistoryEmptyView() {
    val theme = DTheme.current
    val l10n = LocalL10N.current
    Column(
        Modifier.fillMaxWidth()
            .padding(
                top = theme.size.screenHeight / 6,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DAssetScaleImage(
            R.drawable.doglyad_ai_magnifier,
            DAssetImageWidthScale.regular,
        )
        DText(
            l10n[L10NKey.historyEmptyDescription],
            theme.typography.textSmall,
            theme.color.grayscalePlacehold,
            TextAlign.Center,
        )
    }
}
