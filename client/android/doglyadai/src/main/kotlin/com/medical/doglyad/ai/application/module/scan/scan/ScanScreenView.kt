package com.medical.doglyad.ai.module.scan

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.*
import androidx.compose.ui.unit.*
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.R

internal val LocalScanViewModel =
    staticCompositionLocalOf<ScanViewModel> {
        error(
            "ScanScreenView provides its model",
        )
    }

@Composable
fun ScanScreenView(
    viewModel: ScanViewModel,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val focus = remember {
        mutableStateOf<ScanFocus?>(
            null,
        )
    }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    val (isProcessing, isMediaSelectionDisabled) =
        when (state) {
            is ScanGenerationLoadingState -> true to true
            else -> false to viewModel.isPhotoLimitReached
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
        LocalScanViewModel provides viewModel,
        LocalL10N provides viewModel.l10n,
    ) {
        DScreen(
            leading = {
                DButton(
                    action = viewModel::onTapSettings,
                    image = R.drawable.hamberger_menu,
                    isDisabled = isProcessing,
                    style = DButtonStyleType.circle,
                    accessibilityIdentifier = "scan.settings",
                )
            },
            titleContent = {
                DButton(
                    title =
                        viewModel.ultrasoundExaminationType
                            .title,
                    action =
                        viewModel::
                            onTapUltrasoundExaminationType,
                    image = R.drawable.down,
                    isDisabled = isProcessing,
                    style = DButtonStyleType.primaryChip,
                    accessibilityIdentifier = "scan.type",
                )
            },
            onTapBody = viewModel::unfocus,
            content = { toolbarHeight, _ ->
                DMaterialScope {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment =
                            Alignment.BottomCenter,
                    ) {
                        DMaterialSource(
                            Modifier.fillMaxSize(),
                        ) {
                            ScanContentStateView(
                                focus,
                                toolbarHeight,
                                isProcessing,
                                isMediaSelectionDisabled,
                            )
                        }
                        ScanBottomView()
                    }
                }
            },
            keyboardToolbar = {
                if (focus.value != null)
                    ScanKeyboardToolbarView(
                        isProcessing,
                    )
            },
            accessibilityIdentifier = "scan.screen",
        )
    }
}
