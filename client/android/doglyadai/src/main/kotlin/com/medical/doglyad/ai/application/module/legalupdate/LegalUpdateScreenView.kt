package com.medical.doglyad.ai.module.legalupdate

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*

@Composable
fun LegalUpdateScreenView(
    viewModel: LegalUpdateViewModel,
) {
    val theme = DTheme.current
    DScreen(
        title = viewModel.l10n[L10NKey.legalUpdateTitle],
        content = { toolbarHeight, bottomHeight ->
            Column(
                Modifier.fillMaxSize()
                    .padding(
                        start = theme.size.s16,
                        end = theme.size.s16,
                        top = toolbarHeight + theme.size.s16,
                        bottom =
                            bottomHeight + theme.size.s16,
                    ),
                verticalArrangement =
                    Arrangement.spacedBy(
                        theme.size.s16,
                    ),
            ) {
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
                        com.medical.doglyad.ai.ui.R.drawable
                            .doglyad_quiet,
                        DAssetImageWidthScale.regular,
                    )
                }
                DText(
                    viewModel.l10n[
                            L10NKey.legalUpdateDescription],
                    font = theme.typography.textMedium,
                )
                Row(
                    Modifier.fillMaxWidth()
                        .padding(
                            top = theme.size.s8,
                            start = theme.size.s16,
                            end = theme.size.s16,
                        ),
                    verticalAlignment =
                        Alignment.CenterVertically,
                ) {
                    DCheckbox(
                        viewModel.isLegalAccepted,
                        viewModel::onLegalAcceptedChanged,
                        accessibilityIdentifier =
                            "legalUpdate.acceptLegal",
                    )
                    Spacer(
                        Modifier.width(
                            theme.size.s16,
                        ),
                    )
                    DText(
                        viewModel.legalAttributedText(
                            theme,
                        ),
                        modifier =
                            Modifier.weight(
                                1f,
                            ),
                        accessibilityIdentifier =
                            "legalUpdate.links",
                    )
                }
            }
        },
        bottom = {
            Box(
                Modifier.padding(
                    theme.size.s16,
                ),
            ) {
                DButton(
                    title =
                        viewModel.l10n[L10NKey.buttonAccept],
                    action = viewModel::onTapAccept,
                    isDisabled = !viewModel.isLegalAccepted,
                    accessibilityIdentifier =
                        "legalUpdate.accept",
                )
            }
        },
        accessibilityIdentifier = "legalUpdate.screen",
    )
}
