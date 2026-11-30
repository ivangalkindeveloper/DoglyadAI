package com.medical.doglyad.ai.application.error

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import com.medical.doglyad.ai.ui.*

@Composable
fun ErrorInitializationView(
    title: String,
    description: @Composable () -> Unit,
) {
    val theme = DTheme.current
    Column(
        Modifier.fillMaxSize()
            .padding(
                theme.size.s16,
            ),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(
            Modifier.weight(
                1f,
            ),
        )
        Box(
            Modifier.fillMaxWidth()
                .padding(
                    theme.size.s16,
                ),
            contentAlignment = Alignment.Center,
        ) {
            DAssetScaleImage(
                com.medical.doglyad.ai.ui.R.drawable
                    .doglyad_question,
                DAssetImageWidthScale.regular,
            )
        }
        DText(
            title,
            theme.typography.linkMedium,
            alignment = TextAlign.Center,
            modifier =
                Modifier.padding(
                    bottom = theme.size.s16,
                ),
        )
        Box(
            Modifier.fillMaxWidth()
                .padding(
                    horizontal = theme.size.s14,
                )
                .padding(
                    bottom = theme.size.s16,
                ),
            contentAlignment = Alignment.Center,
        ) {
            description()
        }
        Spacer(
            Modifier.weight(
                1f,
            ),
        )
    }
}
