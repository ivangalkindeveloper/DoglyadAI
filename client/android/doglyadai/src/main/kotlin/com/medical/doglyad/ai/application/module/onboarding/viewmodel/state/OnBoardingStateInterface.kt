package com.medical.doglyad.ai.module.onboarding

sealed interface OnBoardingStateInterface {
    val index: Int
    val primaryButtonTitleKey: com.medical.doglyad.ai.application.l10n.L10NKey
}
