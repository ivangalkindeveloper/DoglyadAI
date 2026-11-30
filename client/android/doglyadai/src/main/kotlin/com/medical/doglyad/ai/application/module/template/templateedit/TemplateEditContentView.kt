package com.medical.doglyad.ai.module.templateedit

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
fun TemplateEditContentView(
    focus: MutableState<TemplateEditFocus?>,
    toolbarInset: Dp,
    bottomInset: Dp,
) {
    val viewModel = LocalTemplateEditViewModel.current
    val theme = DTheme.current
    DFocusScrollView(
        focus.value,
        content = {
            Column(
                Modifier.padding(
                    top = toolbarInset + theme.size.s8,
                    bottom = bottomInset + theme.size.s16,
                    start = theme.size.s16,
                    end = theme.size.s16,
                ),
            ) {
                DListButtonCard(
                    title =
                        viewModel.l10n[
                                L10NKey
                                    .templateExaminationTypeLabel],
                    description =
                        viewModel.ultrasoundExaminationType
                            .title,
                    action = viewModel::onTapExaminationType,
                    accessibilityIdentifier =
                        "template.examinationType",
                )
                Spacer(
                    Modifier.height(
                        theme.size.s4,
                    ),
                )
                DTextField(
                    controller =
                        viewModel.nameTextController,
                    title =
                        viewModel.l10n[
                                L10NKey.templateNameLabel],
                    placeholder =
                        viewModel.l10n[
                                L10NKey
                                    .templateNamePlaceholder],
                    focus =
                        DTextFieldFocus(
                            TemplateEditFocus.name,
                            focus,
                        ),
                    mode =
                        DTextFieldSingleLineMode(
                            ImeAction.Next,
                        ),
                    onSubmit = viewModel::onSubmit,
                    accessibilityIdentifier = "template.name",
                )
                Spacer(
                    Modifier.height(
                        theme.size.s4,
                    ),
                )
                DTextField(
                    controller =
                        viewModel.templateTextController,
                    title =
                        viewModel.l10n[
                                L10NKey
                                    .templateContentLabel],
                    placeholder =
                        viewModel.l10n[
                                L10NKey
                                    .templateContentPlaceholder],
                    focus =
                        DTextFieldFocus(
                            TemplateEditFocus.content,
                            focus,
                        ),
                    mode = DTextFieldMultiLineMode(),
                    onSubmit = viewModel::onSubmit,
                    accessibilityIdentifier =
                        "template.content",
                )
                Spacer(
                    Modifier.height(
                        theme.size.s8,
                    ),
                )
                Column(
                    Modifier.padding(
                        horizontal = theme.size.s4,
                    ),
                ) {
                    DText(
                        viewModel.l10n[
                                L10NKey
                                    .templateContentDescription],
                        theme.typography.textXSmall,
                        theme.color.grayscalePlacehold,
                        modifier =
                            Modifier.padding(
                                horizontal = theme.size.s8,
                            ),
                    )
                    Spacer(
                        Modifier.height(
                            theme.size.s8,
                        ),
                    )
                    DText(
                        viewModel.l10n[
                                L10NKey
                                    .templateExampleDescription],
                        theme.typography.textXSmall,
                        theme.color.grayscalePlacehold,
                        modifier =
                            Modifier.fillMaxWidth()
                                .clip(
                                    RoundedCornerShape(
                                        theme.size.s12,
                                    ),
                                )
                                .background(
                                    theme.color.grayscaleInput
                                        .copy(
                                            alpha = .6f,
                                        ),
                                )
                                .padding(
                                    theme.size.s8,
                                ),
                    )
                }
                Spacer(
                    Modifier.height(
                        theme.size.s16,
                    ),
                )
            }
        },
    )
}
