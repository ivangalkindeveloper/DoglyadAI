package com.medical.doglyad.ai.module.readymadetemplatelist

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.view.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun ReadyMadeTemplateListLoadingCardView() {
    val theme = DTheme.current
    Column(
        Modifier.fillMaxWidth()
            .clip(
                RoundedCornerShape(
                    theme.size.cardCornerRadius,
                ),
            )
            .background(
                theme.color.grayscaleBackground,
            )
            .padding(
                theme.size.s16,
            ),
        verticalArrangement =
            Arrangement.spacedBy(
                theme.size.s8,
            ),
    ) {
        Column(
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
        }
        DShimmerTextLines(
            theme.size.s20,
            listOf(
                .92f,
                .76f,
                .85f,
                .58f,
                .88f,
                .66f,
                .94f,
                .52f,
            ),
            spacing = 2.4.dp,
        )
    }
}
