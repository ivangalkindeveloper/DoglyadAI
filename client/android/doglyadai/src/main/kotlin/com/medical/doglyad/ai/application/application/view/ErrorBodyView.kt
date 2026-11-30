package com.medical.doglyad.ai.application.view

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.medical.doglyad.ai.R
import com.medical.doglyad.ai.ui.*

@Composable
fun ErrorBodyView(
    description: String,
) {
    val theme = DTheme.current
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s24,
            ),
    ) {
        DAssetScaleImage(
            R.drawable.doglyad_ai_question,
            DAssetImageWidthScale.regular,
        )
        DText(
            description,
            theme.typography.textSmall,
            theme.color.grayscalePlacehold,
            TextAlign.Center,
        )
    }
}
