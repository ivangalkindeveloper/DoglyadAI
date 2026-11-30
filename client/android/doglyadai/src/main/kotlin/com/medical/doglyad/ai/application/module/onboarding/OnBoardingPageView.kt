package com.medical.doglyad.ai.module.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.medical.doglyad.ai.ui.*

@Composable
fun OnBoardingPageView(
    tag: Int,
    title: String,
    image: Int,
    description: String,
    bottomContent: (@Composable () -> Unit)? = null,
) {
    val theme = DTheme.current
    Column(
        Modifier.fillMaxSize(),
    ) {
        DText(
            title,
            font = theme.typography.displayLargeBold,
        )
        Spacer(
            Modifier.height(
                theme.size.s16,
            ),
        )
        Box(
            Modifier.fillMaxWidth()
                .weight(
                    1f,
                )
                .padding(
                    theme.size.s16,
                ),
            contentAlignment = Alignment.Center,
        ) {
            DAssetScaleImage(
                image,
                DAssetImageWidthScale.regular,
            )
        }
        DText(
            description,
            font = theme.typography.textMedium,
        )
        if (bottomContent != null) bottomContent()
    }
}
