package com.medical.doglyad.ai.module.onboarding

class OnBoardingInitialState constructor() : OnBoardingStateInterface {
    override val primaryButtonTitleKey = com.medical.doglyad.ai.application.l10n.L10NKey.buttonNext
    override val index = 0

    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
