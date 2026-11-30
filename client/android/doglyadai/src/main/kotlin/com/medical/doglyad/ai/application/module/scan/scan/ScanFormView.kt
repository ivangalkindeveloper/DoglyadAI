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
fun ScanFormView(
    focus: MutableState<ScanFocus?>,
    isDisabled: Boolean = false,
) {
    val viewModel = LocalScanViewModel.current
    val theme = DTheme.current
    val l10n = viewModel.l10n
    Column(
        Modifier.padding(
            horizontal = theme.size.s16,
        ),
    ) {
        DTextField(
            controller =
                viewModel.examinationNumberTextController,
            title = l10n[L10NKey.scanExaminationNumberLabel],
            placeholder =
                l10n[
                    L10NKey
                        .scanExaminationNumberPlaceholder],
            focus =
                DTextFieldFocus(
                    ScanFocus.examinationNumber,
                    focus,
                ),
            mode =
                DTextFieldSingleLineMode(
                    androidx.compose.ui.text.input.ImeAction
                        .Next,
                ),
            keyboardType =
                androidx.compose.ui.text.input.KeyboardType
                    .Text,
            onSubmit = viewModel::onSubmit,
            isDisabled = isDisabled,
            accessibilityIdentifier =
                "scan.examinationNumber",
        )
        Spacer(
            Modifier.height(
                theme.size.s4,
            ),
        )
        DTextField(
            controller = viewModel.patientNameTextController,
            title = l10n[L10NKey.scanPatientNameLabel],
            placeholder =
                l10n[L10NKey.scanPatientNamePlaceholder],
            focus =
                DTextFieldFocus(
                    ScanFocus.patientName,
                    focus,
                ),
            mode =
                DTextFieldSingleLineMode(
                    androidx.compose.ui.text.input.ImeAction
                        .Next,
                ),
            keyboardType =
                androidx.compose.ui.text.input.KeyboardType
                    .Text,
            onSubmit = viewModel::onSubmit,
            isDisabled = isDisabled,
            accessibilityIdentifier = "scan.patientName",
        )
        Spacer(
            Modifier.height(
                theme.size.s4,
            ),
        )
        DSegment(
            viewModel.patientGender,
            listOf(
                DSegmentItem(
                    PatientGender.male,
                    l10n[L10NKey.scanGenderMaleLabel],
                ) {
                    viewModel.onTapPatientGender(
                        PatientGender.male,
                    )
                },
                DSegmentItem(
                    PatientGender.female,
                    l10n[L10NKey.scanGenderFemaleLabel],
                ) {
                    viewModel.onTapPatientGender(
                        PatientGender.female,
                    )
                },
            ),
            isDisabled = isDisabled,
            accessibilityIdentifier =
                "scan.patientGender.${viewModel.patientGender.name}",
        )
        Spacer(
            Modifier.height(
                theme.size.s4,
            ),
        )
        ScanDateOfBirthCardView(
            isDisabled,
        )
        Spacer(
            Modifier.height(
                theme.size.s4,
            ),
        )
        DTextField(
            controller =
                viewModel.patientHeightCMTextController,
            title = l10n[L10NKey.scanPatientHeightCMLabel],
            placeholder =
                l10n[L10NKey.scanNumberPlaceholder],
            focus =
                DTextFieldFocus(
                    ScanFocus.patientHeightCM,
                    focus,
                ),
            mode =
                DTextFieldSingleLineMode(
                    androidx.compose.ui.text.input.ImeAction
                        .Next,
                ),
            keyboardType =
                androidx.compose.ui.text.input.KeyboardType
                    .Decimal,
            onSubmit = viewModel::onSubmit,
            isDisabled = isDisabled,
            accessibilityIdentifier = "scan.patientHeightCM",
        )
        Spacer(
            Modifier.height(
                theme.size.s4,
            ),
        )
        DTextField(
            controller =
                viewModel.patientWeightKGTextController,
            title = l10n[L10NKey.scanPatientWeightKGLabel],
            placeholder =
                l10n[L10NKey.scanNumberPlaceholder],
            focus =
                DTextFieldFocus(
                    ScanFocus.patientWeightKG,
                    focus,
                ),
            mode =
                DTextFieldSingleLineMode(
                    androidx.compose.ui.text.input.ImeAction
                        .Next,
                ),
            keyboardType =
                androidx.compose.ui.text.input.KeyboardType
                    .Decimal,
            onSubmit = viewModel::onSubmit,
            isDisabled = isDisabled,
            accessibilityIdentifier = "scan.patientWeightKG",
        )
        Spacer(
            Modifier.height(
                theme.size.s4,
            ),
        )
        DTextField(
            controller =
                viewModel.patientComplaintsTextController,
            title = l10n[L10NKey.scanPatientComplaintsLabel],
            placeholder =
                l10n[
                    L10NKey
                        .scanPatientComplaintsPlaceholder],
            focus =
                DTextFieldFocus(
                    ScanFocus.patientComplaints,
                    focus,
                ),
            mode = DTextFieldMultiLineMode(),
            keyboardType =
                androidx.compose.ui.text.input.KeyboardType
                    .Text,
            onSubmit = viewModel::onSubmit,
            isDisabled = isDisabled,
            accessibilityIdentifier =
                "scan.patientComplaints",
        )
        Spacer(
            Modifier.height(
                theme.size.s4,
            ),
        )
        DTextField(
            controller =
                viewModel
                    .examinationDescriptionTextController,
            title =
                l10n[
                    L10NKey.scanExaminationDescriptionLabel],
            placeholder =
                l10n[
                    L10NKey
                        .scanExaminationDescriptionPlaceholder],
            focus =
                DTextFieldFocus(
                    ScanFocus.examinationDescription,
                    focus,
                ),
            mode = DTextFieldMultiLineMode(),
            keyboardType =
                androidx.compose.ui.text.input.KeyboardType
                    .Text,
            onSubmit = viewModel::onSubmit,
            isDisabled = isDisabled,
            accessibilityIdentifier =
                "scan.examinationDescription",
        )
        Spacer(
            Modifier.height(
                theme.size.s4,
            ),
        )
        DToggleCard(
            l10n[
                L10NKey
                    .scanPatientPreparedForExaminationLabel],
            value =
                viewModel.isPatientPreparedForExamination,
            action =
                viewModel::
                    togglePatientPreparedForExamination,
            isDisabled = isDisabled,
            accessibilityIdentifier =
                "scan.isPatientPreparedForExamination",
        )
        Spacer(
            Modifier.height(
                theme.size.s16,
            ),
        )
        ScanTemplateCardView(
            isDisabled,
        )
        Spacer(
            Modifier.height(
                theme.size.s16,
            ),
        )
        com.medical.doglyad.ai.application.view
            .NeuralModelCardView(
                viewModel.selectedNeuralModelTitle,
                viewModel.availableRequestCount,
                viewModel::onTapNeuralModelSelection,
                isDisabled,
            )
        Spacer(
            Modifier.height(
                theme.size.s16,
            ),
        )
        com.medical.doglyad.ai.application.view
            .SettingsAICardView(
                viewModel.settingsAI,
                viewModel::onTapSettingsAI,
                isDisabled,
            )
        DButton(
            title = l10n[L10NKey.buttonClear],
            action = viewModel::onTapClear,
            isDisabled = isDisabled,
            style = DButtonStyleType.primaryText,
            accessibilityIdentifier = "scan.clear",
        )
        when (viewModel.environmentType) {
            com.medical.doglyad.ai.core.environment.EnvironmentType.development ->
                DButton(
                    title =
                        l10n[
                            L10NKey
                                .scanFillDevelopmentButton],
                    action = viewModel::onTapFillDevelopment,
                    isDisabled = isDisabled,
                    style = DButtonStyleType.primaryText,
                )
            com.medical.doglyad.ai.core.environment.EnvironmentType.production -> Unit
        }
    }
}
