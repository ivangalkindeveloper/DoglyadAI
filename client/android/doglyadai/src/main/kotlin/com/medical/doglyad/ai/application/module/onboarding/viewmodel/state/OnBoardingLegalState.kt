package com.medical.doglyad.ai.module.onboarding

data class OnBoardingLegalState
constructor(
    val isLegalAccepted: Boolean = false,
) : OnBoardingStateInterface {
    override val primaryButtonTitleKey =
        com.medical.doglyad.ai.application.l10n.L10NKey.buttonAccept
    override val index = 2
}
