package com.medical.doglyad.ai.module.onboarding

data class OnBoardingErrorState
constructor(
    private val error: Throwable,
) : OnBoardingStateInterface {
    override val primaryButtonTitleKey = com.medical.doglyad.ai.application.l10n.L10NKey.buttonStart
    override val index = 4
}
