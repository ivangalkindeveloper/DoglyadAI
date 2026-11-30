package com.medical.doglyad.ai.module.templateedit

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.*
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.application.view.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.R

internal val LocalTemplateEditViewModel =
    staticCompositionLocalOf<TemplateEditViewModel> {
        error(
            "TemplateEdit owner is required",
        )
    }

@Composable
fun TemplateEditScreenView(
    viewModel: TemplateEditViewModel,
) {
    val theme = DTheme.current
    val focusManager = LocalFocusManager.current
    val focus = remember {
        mutableStateOf<TemplateEditFocus?>(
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
    val state by viewModel.state.collectAsStateWithLifecycle()
    val (title, action, isDeleteDisabled) =
        when (state) {
            is TemplateEditInitializationErrorState ->
                Triple(
                    L10NKey.buttonUpdate,
                    viewModel::onTapRetryInitialization,
                    true,
                )
            else ->
                Triple(
                    L10NKey.buttonSave,
                    viewModel::onTapSave,
                    false,
                )
        }
    CompositionLocalProvider(
        LocalTemplateEditViewModel provides viewModel,
        LocalL10N provides viewModel.l10n,
    ) {
        DScreen(
            title =
                viewModel.l10n[L10NKey.templateEditTitle],
            onTapBack = viewModel::onTapBack,
            onTapBody = viewModel::unfocus,
            trailing = {
                DButton(
                    image = R.drawable.delete,
                    action = viewModel::onTapDelete,
                    isDisabled = isDeleteDisabled,
                    style = DButtonStyleType.circle,
                    accessibilityIdentifier =
                        "template.delete",
                )
            },
            content = { toolbarInset, bottomInset ->
                TemplateEditContentView(
                    focus,
                    toolbarInset,
                    bottomInset,
                )
            },
            bottom = {
                Box(
                    Modifier.padding(
                        theme.size.s16,
                    ),
                ) {
                    DButton(
                        title = viewModel.l10n[title],
                        action = action,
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
            accessibilityIdentifier = "templateEdit.screen",
        )
    }
}
