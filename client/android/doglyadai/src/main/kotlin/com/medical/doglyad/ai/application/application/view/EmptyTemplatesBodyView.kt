package com.medical.doglyad.ai.application.view

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.input.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.view.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.R

@Composable
fun EmptyTemplatesBodyView(
    description: String,
) {
    val theme = DTheme.current
    Column(
        Modifier.fillMaxWidth(),
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s24,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        DAssetScaleImage(
            R.drawable.doglyad_file,
            DAssetImageWidthScale.regular,
        )
        DText(
            description,
            theme.typography.textSmall,
            theme.color.grayscalePlacehold,
            alignment = TextAlign.Center,
        )
    }
}
