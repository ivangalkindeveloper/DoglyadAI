package com.medical.doglyad.ai.module.onboarding

class OnBoardingExaminationTypeState constructor() : OnBoardingStateInterface {
    override val primaryButtonTitleKey =
        com.medical.doglyad.ai.application.l10n.L10NKey.buttonSelectType
    override val index = 3

    override fun equals(
        other: Any?,
    ): Boolean = other?.javaClass == javaClass

    override fun hashCode(): Int = javaClass.hashCode()
}
