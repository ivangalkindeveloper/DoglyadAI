package com.medical.doglyad.ai.module.templateadd

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.view.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*

internal val LocalTemplateAddViewModel =
    staticCompositionLocalOf<TemplateAddViewModel> {
        error(
            "TemplateAdd owner is required",
        )
    }

@Composable
fun TemplateAddScreenView(
    viewModel: TemplateAddViewModel,
) {
    val theme = DTheme.current
    val focusManager = LocalFocusManager.current
    val focus = remember {
        mutableStateOf<TemplateAddFocus?>(
            null,
        )
    }
    LaunchedEffect(
        viewModel.focus,
    ) {
        focus.value = viewModel.focus
        if (viewModel.focus == null) focusManager.clearFocus()
    }
    LaunchedEffect(
        focus.value,
    ) {
        viewModel.onFocusChanged(
            focus.value,
        )
    }
    CompositionLocalProvider(
        LocalTemplateAddViewModel provides viewModel,
        LocalL10N provides viewModel.l10n,
    ) {
        DScreen(
            title = viewModel.l10n[L10NKey.templateAddTitle],
            onTapBack = viewModel::onTapBack,
            onTapBody = viewModel::unfocus,
            content = { toolbarInset, bottomInset ->
                DFocusScrollView(
                    focus.value,
                    content = {
                        Column(
                            Modifier.padding(
                                top =
                                    toolbarInset +
                                        theme.size.s8,
                                bottom =
                                    bottomInset +
                                        theme.size.s16,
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
                                action =
                                    viewModel::
                                        onTapExaminationType,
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
                                    viewModel
                                        .nameTextController,
                                title =
                                    viewModel.l10n[
                                            L10NKey
                                                .templateNameLabel],
                                placeholder =
                                    viewModel.l10n[
                                            L10NKey
                                                .templateNamePlaceholder],
                                focus =
                                    DTextFieldFocus(
                                        TemplateAddFocus
                                            .name,
                                        focus,
                                    ),
                                mode =
                                    DTextFieldSingleLineMode(
                                        ImeAction.Next,
                                    ),
                                onSubmit =
                                    viewModel::onSubmit,
                                accessibilityIdentifier =
                                    "template.name",
                            )
                            Spacer(
                                Modifier.height(
                                    theme.size.s4,
                                ),
                            )
                            DTextField(
                                controller =
                                    viewModel
                                        .templateTextController,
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
                                        TemplateAddFocus
                                            .content,
                                        focus,
                                    ),
                                mode =
                                    DTextFieldMultiLineMode(),
                                onSubmit =
                                    viewModel::onSubmit,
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
                                    horizontal =
                                        theme.size.s4,
                                ),
                            ) {
                                DText(
                                    viewModel.l10n[
                                            L10NKey
                                                .templateContentDescription],
                                    theme.typography
                                        .textXSmall,
                                    theme.color
                                        .grayscalePlacehold,
                                    modifier =
                                        Modifier.padding(
                                            horizontal =
                                                theme.size.s8,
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
                                    theme.typography
                                        .textXSmall,
                                    theme.color
                                        .grayscalePlacehold,
                                    modifier =
                                        Modifier.fillMaxWidth()
                                            .clip(
                                                RoundedCornerShape(
                                                    theme.size
                                                        .s12,
                                                ),
                                            )
                                            .background(
                                                theme.color.grayscaleInput
                                                    .copy(
                                                        alpha =
                                                            .6f,
                                                    ),
                                            )
                                            .padding(
                                                theme.size.s8,
                                            ),
                                )
                            }
                            Spacer(
                                Modifier.height(
                                    theme.size.s8,
                                ),
                            )
                            DButton(
                                title =
                                    viewModel.l10n[
                                            L10NKey
                                                .templateAddReadyMadeTemplatesButton],
                                action =
                                    viewModel::
                                        onTapReadyMadeTemplates,
                                style =
                                    DButtonStyleType.card,
                                accessibilityIdentifier =
                                    "template.readyMade",
                            )
                            Spacer(
                                Modifier.height(
                                    theme.size.s16,
                                ),
                            )
                        }
                    },
                )
            },
            bottom = {
                Box(
                    Modifier.padding(
                        theme.size.s16,
                    ),
                ) {
                    DButton(
                        title =
                            viewModel.l10n[
                                    L10NKey.buttonSave],
                        action = viewModel::onTapSave,
                        accessibilityIdentifier =
                            "template.save",
                    )
                }
            },
            keyboardToolbar = {
                if (focus.value != null)
                    DToolbar(
                        onTapUp =
                            if (viewModel.isPreviousFieldFocusable) viewModel::onTapToolbarUp
                            else null,
                        onTapDown =
                            if (viewModel.isNextFieldFocusable) viewModel::onTapToolbarDown
                            else null,
                        onTapDone = viewModel::unfocus,
                        trailButtons =
                            listOf(
                                {
                                DToolbarButton(
                                    DToolbarButton.Style
                                        .primaryDefault,
                                    content =
                                        DToolbarButton.Content
                                            .Text(
                                                viewModel.l10n[
                                                        L10NKey
                                                            .buttonSave],
                                            ),
                                    action =
                                        viewModel::onTapSave,
                                )
                            },
                                ),
                    )
            },
            accessibilityIdentifier = "templateAdd.screen",
        )
    }
}
