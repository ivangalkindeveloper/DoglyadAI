package com.medical.doglyad.ai.ui

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.semantics.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.*

@Composable
internal fun DScreenToolbarView(
    title: String?,
    subTitle: String?,
    onTapBack: (() -> Unit)?,
    leadingView: (@Composable () -> Unit)?,
    titleView: (@Composable () -> Unit)?,
    trailingView: (@Composable () -> Unit)?,
    toolbarContent: (@Composable () -> Unit)?,
    modifier: Modifier = Modifier,
) {
    val theme = DTheme.current
    Column(
        modifier
            .fillMaxWidth()
            .dMaterial(
                DMaterial.ultraThinMaterial,
                DRoundedCorner(
                    theme.size.adaptiveCornerRadius,
                    setOf(
                        DRoundedCorner.Corner.bottomLeft,
                        DRoundedCorner.Corner.bottomRight,
                    ),
                ),
            )
            .statusBarsPadding()
            .padding(
                top = theme.size.s2,
                bottom = theme.size.adaptiveCornerRadius / 4,
            ),
    ) {
        Row(
            Modifier.fillMaxWidth()
                .padding(
                    horizontal =
                        theme.size.adaptiveCornerRadius / 4,
                ),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Row(
                Modifier.size(
                    theme.size.s56,
                ),
                verticalAlignment =
                    Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.spacedBy(
                        theme.size.s8,
                    ),
            ) {
                if (onTapBack != null)
                    DButton(
                        action = onTapBack,
                        image = R.drawable.back,
                        style = DButtonStyleType.circle,
                        accessibilityIdentifier =
                            "navigation.back",
                    )
                if (leadingView != null) leadingView()
            }
            Column(
                Modifier.weight(
                    1f,
                ),
                horizontalAlignment =
                    Alignment.CenterHorizontally,
            ) {
                if (titleView != null) titleView()
                if (title != null)
                    DText(
                        title,
                        font = theme.typography.linkSmall,
                        alignment = TextAlign.Center,
                    )
                if (subTitle != null)
                    DText(
                        subTitle,
                        font = theme.typography.textXSmall,
                        color = theme.color.grayscaleLabel,
                        alignment = TextAlign.Center,
                    )
            }
            Row(
                Modifier.size(
                    theme.size.s56,
                ),
                verticalAlignment =
                    Alignment.CenterVertically,
                horizontalArrangement =
                    Arrangement.spacedBy(
                        theme.size.s8,
                    ),
            ) {
                if (trailingView != null) trailingView()
            }
        }
        if (toolbarContent != null) toolbarContent()
    }
}
