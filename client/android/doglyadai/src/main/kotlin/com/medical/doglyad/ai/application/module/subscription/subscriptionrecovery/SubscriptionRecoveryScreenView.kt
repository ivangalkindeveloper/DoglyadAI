package com.medical.doglyad.ai.module.subscriptionrecovery

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.ui.*

@Composable
fun SubscriptionRecoveryScreenView(
    viewModel: SubscriptionRecoveryViewModel,
) {
    val theme = DTheme.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isProcessing =
        when (state) {
            is SubscriptionRecoveryRestoreLoadingState -> true
            is SubscriptionRecoveryInitialState -> false
        }
    val focus = remember {
        mutableStateOf<SubscriptionRecoveryFocus?>(
            null,
        )
    }
    val focusManager = LocalFocusManager.current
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
        LocalL10N provides viewModel.l10n,
    ) {
        DScreen(
            title =
                viewModel.l10n[
                        L10NKey.subscriptionRecoveryTitle],
            onTapBack = viewModel::onTapBack,
            onTapBody = viewModel::unfocus,
            content = { toolbarInset, bottomInset ->
                DFocusScrollView(
                    focus.value,
                    content = {
                        Column(
                            modifier =
                                Modifier.padding(
                                    PaddingValues(
                                        start =
                                            theme.size.s16,
                                        end = theme.size.s16,
                                        top =
                                            toolbarInset +
                                                theme.size
                                                    .s16,
                                        bottom =
                                            bottomInset +
                                                theme.size
                                                    .s24,
                                    ),
                                ),
                            verticalArrangement =
                                Arrangement.spacedBy(
                                    theme.size.s16,
                                ),
                        ) {
                            DTextField(
                                controller =
                                    viewModel
                                        .recoveryTextController,
                                title =
                                    viewModel.l10n[
                                            L10NKey
                                                .subscriptionRecoveryKeyLabel],
                                placeholder =
                                    viewModel.l10n[
                                            L10NKey
                                                .subscriptionRecoveryKeyPlaceholder],
                                focus =
                                    DTextFieldFocus(
                                        SubscriptionRecoveryFocus
                                            .key,
                                        focus,
                                    ),
                                mode =
                                    DTextFieldSingleLineMode(
                                        ImeAction.Done,
                                    ),
                                keyboardType =
                                    KeyboardType.Ascii,
                                onSubmit =
                                    viewModel::onTapRestore,
                                accessibilityIdentifier =
                                    "subscriptionRecovery.input",
                            )
                            DText(
                                viewModel.l10n[
                                        L10NKey
                                            .subscriptionRecoveryRestoreDescription],
                                font =
                                    theme.typography
                                        .textSmall,
                                color =
                                    theme.color
                                        .grayscaleLabel,
                                modifier =
                                    Modifier.padding(
                                        horizontal =
                                            theme.size.s8,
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
                                    L10NKey
                                        .subscriptionRecoveryRestoreButton],
                        action = viewModel::onTapRestore,
                        isLoading = isProcessing,
                        accessibilityIdentifier =
                            "subscriptionRecovery.restore",
                    )
                }
            },
            keyboardToolbar = {
                if (focus.value != null)
                    DToolbar(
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
                                                            .subscriptionRecoveryRestoreButton],
                                            ),
                                    action =
                                        viewModel::
                                            onTapRestore,
                                )
                            },
                                ),
                    )
            },
            accessibilityIdentifier =
                "subscriptionRecovery.screen",
        )
    }
}
