package com.medical.doglyad.ai.module.patientconsent

import androidx.compose.runtime.*
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.R

internal val LocalPatientConsentViewModel =
    staticCompositionLocalOf<PatientConsentViewModel> {
        error(
            "PatientConsentBottomSheetView must supply its view model",
        )
    }

@Composable
fun PatientConsentBottomSheetView(
    viewModel: PatientConsentViewModel,
) {
    CompositionLocalProvider(
        LocalPatientConsentViewModel provides viewModel,
    ) {
        DInfoBottomSheet(
            fraction = 0.6,
            title =
                viewModel.l10n[L10NKey.patientConsentTitle],
            image = R.drawable.doglyad_question,
            description =
                viewModel.l10n[
                        L10NKey.patientConsentDescription],
            content = { PatientConsentCheckboxView() },
            buttonTitle =
                viewModel.l10n[L10NKey.buttonConfirm],
            onTap = viewModel::onTapConfirm,
            onDismiss = viewModel::onTapBack,
            accessibilityIdentifier = "patientConsent.sheet",
            buttonAccessibilityIdentifier =
                "patientConsent.confirm",
        )
    }
}
