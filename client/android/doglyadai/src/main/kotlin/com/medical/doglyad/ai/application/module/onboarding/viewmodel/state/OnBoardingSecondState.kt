package com.medical.doglyad.ai.module.onboarding

class OnBoardingSecondState constructor() : OnBoardingStateInterface {
    override val primaryButtonTitleKey = com.medical.doglyad.ai.application.l10n.L10NKey.buttonNext
    override val index = 1

    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
