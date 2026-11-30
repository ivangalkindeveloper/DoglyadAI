package com.medical.doglyad.ai.module.patientconsent

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.medical.doglyad.ai.application.l10n.L10NKey
import com.medical.doglyad.ai.ui.*

@Composable
fun PatientConsentCheckboxView() {
    val viewModel = LocalPatientConsentViewModel.current
    val state by viewModel.state.collectAsStateWithLifecycle()
    val theme = DTheme.current
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement =
            Arrangement.spacedBy(
                theme.size.s16,
                Alignment.CenterHorizontally,
            ),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        DCheckbox(
            state.isDoNotAskAgain,
            viewModel::onDoNotAskAgainChanged,
            accessibilityIdentifier =
                if (state.isDoNotAskAgain) "patientConsent.doNotAsk.selected"
                else "patientConsent.doNotAsk.unselected",
        )
        DText(
            viewModel.l10n[
                    L10NKey
                        .patientConsentDoNotAskAgainLabel],
            theme.typography.textSmall,
            color = theme.color.grayscaleHeader,
        )
    }
}
