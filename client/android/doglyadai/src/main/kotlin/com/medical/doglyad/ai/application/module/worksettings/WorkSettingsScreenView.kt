package com.medical.doglyad.ai.module.worksettings

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.input.*
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.ui.*

@Composable
fun WorkSettingsScreenView(
    viewModel: WorkSettingsViewModel,
) {
    val theme = DTheme.current
    val focusManager = LocalFocusManager.current
    val focus = remember {
        mutableStateOf<WorkSettingsFocus?>(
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
    DScreen(
        title = viewModel.l10n[L10NKey.workSettingsTitle],
        onTapBack = viewModel::onTapBack,
        onTapBody = viewModel::unfocus,
        bottom = {
            androidx.compose.foundation.layout.Column(
                androidx.compose.ui.Modifier.fillMaxWidth()
                    .padding(
                        DTheme.current.size.s16,
                    ),
                verticalArrangement =
                    androidx.compose.foundation.layout.Arrangement
                        .spacedBy(
                            DTheme.current.size.s8,
                        ),
            ) {
                DButton(
                    title =
                        viewModel.l10n[L10NKey.buttonSave],
                    action = viewModel::onTapSave,
                    accessibilityIdentifier =
                        "workSettings.save",
                )
            }
        },
        content = { toolbarInset, bottomInset ->
            DFocusScrollView(
                focus.value,
                content = {
                    Column(
                        modifier =
                            Modifier.padding(
                                PaddingValues(
                                    top =
                                        toolbarInset +
                                            theme.size.s16,
                                    bottom =
                                        bottomInset +
                                            theme.size.s16,
                                    start = theme.size.s16,
                                    end = theme.size.s16,
                                ),
                            ),
                        verticalArrangement =
                            Arrangement.spacedBy(
                                theme.size.s16,
                            ),
                    ) {
                        Column {
                            DTextField(
                                controller =
                                    viewModel
                                        .emailTextController,
                                title =
                                    viewModel.l10n[
                                            L10NKey
                                                .workSettingsEmailLabel],
                                placeholder =
                                    viewModel.l10n[
                                            L10NKey
                                                .workSettingsEmailPlaceholder],
                                focus =
                                    DTextFieldFocus(
                                        WorkSettingsFocus
                                            .email,
                                        focus,
                                    ),
                                mode =
                                    DTextFieldSingleLineMode(
                                        ImeAction.Done,
                                    ),
                                keyboardType =
                                    KeyboardType.Email,
                                autocapitalization =
                                    KeyboardCapitalization
                                        .None,
                                onSubmit =
                                    viewModel::onSubmit,
                                accessibilityIdentifier =
                                    "workSettings.email",
                            )
                            DText(
                                viewModel.l10n[
                                        L10NKey
                                            .workSettingsEmailDescription],
                                font =
                                    theme.typography
                                        .textXSmall,
                                color =
                                    theme.color
                                        .grayscalePlacehold,
                                modifier =
                                    Modifier.padding(
                                        top = theme.size.s4,
                                        start =
                                            theme.size.s8,
                                        end = theme.size.s8,
                                    ),
                            )
                        }
                        DToggleCard(
                            viewModel.l10n[
                                    L10NKey
                                        .workSettingsPatientConsentLabel],
                            viewModel.l10n[
                                    L10NKey
                                        .workSettingsPatientConsentDescription],
                            viewModel.isNeedPatientConsent,
                            viewModel::togglePatientConsent,
                            accessibilityIdentifier =
                                "userSettings.patientConsent",
                        )
                        DToggleCard(
                            viewModel.l10n[
                                    L10NKey
                                        .workSettingsRecommendationsLabel],
                            viewModel.l10n[
                                    L10NKey
                                        .workSettingsRecommendationsDescription],
                            viewModel
                                .isRecommendationsIncluded,
                            viewModel::
                                toggleRecommendationsIncluded,
                            accessibilityIdentifier =
                                "userSettings.recommendations",
                        )
                        DToggleCard(
                            viewModel.l10n[
                                    L10NKey
                                        .workSettingsPhotoRemarksLabel],
                            viewModel.l10n[
                                    L10NKey
                                        .workSettingsPhotoRemarksDescription],
                            viewModel.isPhotoRemarks,
                            viewModel::togglePhotoRemarks,
                            accessibilityIdentifier =
                                "userSettings.photoRemarks",
                        )
                        DToggleCard(
                            viewModel.l10n[
                                    L10NKey
                                        .workSettingsDescriptionRemarksLabel],
                            viewModel.l10n[
                                    L10NKey
                                        .workSettingsDescriptionRemarksDescription],
                            viewModel.isDescriptionRemarks,
                            viewModel::
                                toggleDescriptionRemarks,
                            accessibilityIdentifier =
                                "userSettings.descriptionRemarks",
                        )
                    }
                },
            )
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
                                                        .buttonSave],
                                        ),
                                action = viewModel::onTapSave,
                            )
                        },
                            ),
                )
        },
        accessibilityIdentifier = "workSettings.screen",
    )
}
