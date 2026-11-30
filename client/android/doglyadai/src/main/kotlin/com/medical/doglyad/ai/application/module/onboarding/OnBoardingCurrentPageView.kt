package com.medical.doglyad.ai.module.onboarding

import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.ui.*
import com.medical.doglyad.ai.ui.R

@Composable
fun OnBoardingCurrentPageView(
    state: OnBoardingStateInterface,
) {
    val viewModel = LocalOnBoardingViewModel.current
    val theme = DTheme.current
    val l10n = viewModel.l10n
    when (val current = state) {
        is OnBoardingInitialState ->
            OnBoardingPageView(
                0,
                l10n[L10NKey.onBoardingFirstTitle],
                R.drawable.doglyad_stars,
                l10n[L10NKey.onBoardingFirstDescription],
            )
        is OnBoardingSecondState ->
            OnBoardingPageView(
                1,
                l10n[L10NKey.onBoardingSecondTitle],
                R.drawable.doglyad_ultrasound_machine,
                l10n[L10NKey.onBoardingSecondDescription],
            )
        is OnBoardingLegalState ->
            OnBoardingPageView(
                2,
                l10n[L10NKey.onBoardingThirdTitle],
                R.drawable.doglyad_quiet,
                l10n[L10NKey.onBoardingThirdDescription],
            ) {
                Row(
                    Modifier.fillMaxWidth()
                        .padding(
                            top = theme.size.s16,
                            start = theme.size.s16,
                            end = theme.size.s16,
                        ),
                    verticalAlignment =
                        Alignment.CenterVertically,
                ) {
                    DCheckbox(
                        current.isLegalAccepted,
                        viewModel::onLegalAcceptedChanged,
                        accessibilityIdentifier =
                            "onboarding.acceptLegal",
                    )
                    Spacer(
                        Modifier.width(
                            theme.size.s16,
                        ),
                    )
                    DText(
                        viewModel.legalAttributedText(
                            theme,
                        ),
                        accessibilityIdentifier =
                            "onboarding.links",
                    )
                }
            }
        is OnBoardingExaminationTypeState ->
            OnBoardingPageView(
                3,
                l10n[L10NKey.onBoardingFourthTitle],
                R.drawable.doglyad_question,
                l10n[L10NKey.onBoardingFourthDescription],
            )
        is OnBoardingFinalState,
        is OnBoardingLoadingState,
        is OnBoardingErrorState ->
            OnBoardingPageView(
                4,
                l10n[L10NKey.onBoardingFifthTitle],
                R.drawable.doglyad_table,
                l10n[L10NKey.onBoardingFifthDescription],
            )
    }
}
