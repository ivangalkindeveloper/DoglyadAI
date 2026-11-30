package com.medical.doglyad.ai.module.onboarding

class OnBoardingLoadingState constructor() : OnBoardingStateInterface {
    override val primaryButtonTitleKey = com.medical.doglyad.ai.application.l10n.L10NKey.buttonStart
    override val index = 4

    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
