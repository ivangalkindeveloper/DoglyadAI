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
fun NeuralModelValueRowView(
    title: String,
    value: String,
) {
    val theme = DTheme.current
    Row(
        horizontalArrangement =
            Arrangement.spacedBy(
                theme.size.s4,
            ),
        verticalAlignment = Alignment.Bottom,
    ) {
        DText(
            title,
            theme.typography.textXSmall,
            theme.color.grayscalePlacehold,
        )
        DText(
            value,
            theme.typography.linkSmall,
            maxLines = 2,
        )
    }
}
