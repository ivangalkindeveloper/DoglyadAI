package com.medical.doglyad.ai.module.about

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.ui.*

@Composable
fun AboutBottomSheetView(
    viewModel: AboutViewModel,
) {
    val theme = DTheme.current
    CompositionLocalProvider(
        LocalL10N provides viewModel.l10n,
    ) {
        DBottomSheet(
            title =
                viewModel.l10n[L10NKey.menuAboutAppButton],
            onDismiss = viewModel::onTapBack,
            fraction = .6,
            content = { toolbarInset, bottomInset ->
                Column(
                    Modifier.fillMaxWidth()
                        .padding(
                            theme.size.s16,
                        )
                        .padding(
                            top = toolbarInset,
                            bottom = bottomInset,
                        ),
                    verticalArrangement =
                        Arrangement.spacedBy(
                            0.dp,
                        ),
                    horizontalAlignment =
                        Alignment.CenterHorizontally,
                ) {
                    DAssetScaleImage(
                        com.medical.doglyad.ai.ui.R.drawable
                            .doglyad_stars,
                        DAssetImageWidthScale.regular,
                    )
                    DText(
                        viewModel.l10n[
                                L10NKey.aboutDescription],
                        font = theme.typography.textSmall,
                        color = theme.color.grayscaleHeader,
                        alignment = TextAlign.Center,
                        modifier =
                            Modifier.padding(
                                bottom = theme.size.s8,
                            ),
                    )
                    DText(
                        viewModel.versionDescription,
                        font = theme.typography.textSmall,
                        color =
                            theme.color.grayscalePlacehold,
                        alignment = TextAlign.Center,
                    )
                }
            },
            bottom = {
                DText(
                    viewModel.contactAttributedText(
                        theme,
                    ),
                    alignment = TextAlign.Center,
                    modifier =
                        Modifier.fillMaxWidth()
                            .padding(
                                theme.size.s16,
                            ),
                    accessibilityIdentifier = "about.contact",
                )
            },
            accessibilityIdentifier = "about.sheet",
        )
    }
}
