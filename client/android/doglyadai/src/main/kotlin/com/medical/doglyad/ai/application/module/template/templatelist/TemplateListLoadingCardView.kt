package com.medical.doglyad.ai.module.templatelist

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.medical.doglyad.ai.ui.*

@Composable
fun TemplateListLoadingCardView() {
    val theme = DTheme.current
    DCard(
        action = {},
        content = {
            Column(
                Modifier.fillMaxWidth(),
                verticalArrangement =
                    Arrangement.spacedBy(
                        theme.size.s4,
                    ),
            ) {
                DShimmerTextLines(
                    theme.size.s18,
                    listOf(
                        .62f,
                    ),
                )
                DShimmerTextLines(
                    theme.size.s18,
                    listOf(
                        .78f,
                    ),
                )
                DShimmerTextLines(
                    theme.size.s16,
                    listOf(
                        .92f,
                        .76f,
                        .85f,
                        .56f,
                    ),
                )
            }
        },
    )
}
