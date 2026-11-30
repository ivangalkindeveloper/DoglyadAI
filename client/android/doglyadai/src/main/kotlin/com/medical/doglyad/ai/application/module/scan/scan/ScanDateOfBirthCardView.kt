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
fun ScanDateOfBirthCardView(
    isDisabled: Boolean = false,
) {
    val viewModel = LocalScanViewModel.current
    val theme = DTheme.current
    val date =
        java.time.LocalDate.parse(
                viewModel.patientDateOfBirth.take(
                    10,
                ),
            )
            .format(
                java.time.format.DateTimeFormatter
                    .ofLocalizedDate(
                        java.time.format.FormatStyle.SHORT,
                    )
                    .withLocale(
                        viewModel.l10n.locale,
                    ),
            )
    DCard(
        action = viewModel::onTapPatientDateOfBirth,
        content = {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment =
                    Alignment.CenterVertically,
            ) {
                DText(
                    "${viewModel.l10n[L10NKey.scanPatientDateOfBirthLabel]}: $date",
                    theme.typography.linkSmall,
                )
                Spacer(
                    Modifier.width(
                        theme.size.s8,
                    ),
                )
                DText(
                    "(${viewModel.patientAge} ${viewModel.l10n[L10NKey.scanPatientDateOfBirthAgeLabel]})",
                    theme.typography.textXSmall,
                    theme.color.grayscalePlacehold,
                )
            }
        },
        isDisabled = isDisabled,
    )
}
