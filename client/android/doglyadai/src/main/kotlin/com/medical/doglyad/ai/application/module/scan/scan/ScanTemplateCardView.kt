package com.medical.doglyad.ai.module.scan

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

@Composable
fun ScanTemplateCardView(
    isDisabled: Boolean = false,
) {
    val viewModel = LocalScanViewModel.current
    val theme = DTheme.current
    val template = viewModel.template
    Column {
        DText(
            viewModel.l10n[
                    L10NKey.scanTemplateCardTitleLabel],
            theme.typography.textSmall,
            theme.color.grayscalePlacehold,
            modifier =
                Modifier.padding(
                        horizontal = theme.size.s8,
                    )
                    .padding(
                        bottom = theme.size.s8,
                    ),
        )
        Box {
            DCard(
                action = viewModel::onTapSelectedTemplate,
                content = {
                    Column(
                        Modifier.fillMaxWidth()
                            .padding(
                                end =
                                    if (template == null) 0.dp
                                    else theme.size.s32,
                            ),
                        verticalArrangement =
                            Arrangement.spacedBy(
                                theme.size.s4,
                            ),
                    ) {
                        DText(
                            template?.ultrasoundExaminationType?.title
                                ?: viewModel.ultrasoundExaminationType
                                    .title,
                            theme.typography.linkSmall,
                        )
                        if (template != null) {
                            DText(
                                template.name,
                                theme.typography.textSmall,
                                theme.color
                                    .grayscalePlacehold,
                            )
                            DText(
                                template.content,
                                theme.typography.textXSmall,
                                theme.color
                                    .grayscalePlacehold,
                                maxLines = 4,
                            )
                        } else
                            DText(
                                viewModel.l10n[
                                        L10NKey
                                            .scanTemplateCardNoTemplateLabel],
                                theme.typography.textXSmall,
                                theme.color
                                    .grayscalePlacehold,
                            )
                    }
                },
                isDisabled = isDisabled,
                accessibilityIdentifier = "scan.template",
            )
            if (template != null)
                Box(
                    Modifier.align(
                            Alignment.TopEnd,
                        )
                        .padding(
                            theme.size.s14,
                        ),
                ) {
                    DCloseButton(
                        action =
                            viewModel::onTapResetTemplate,
                        isDisabled = isDisabled,
                        accessibilityIdentifier =
                            "scan.template.reset",
                    )
                }
        }
        if (!viewModel.isTemplateCompatible)
            DText(
                viewModel.l10n[
                        L10NKey
                            .scanTemplateCardExaminationTypeMismatchDescription],
                theme.typography.textXSmall,
                theme.color.dangerDefault,
                modifier =
                    Modifier.padding(
                        top = theme.size.s4,
                        start = theme.size.s8,
                        end = theme.size.s8,
                    ),
            )
    }
}
