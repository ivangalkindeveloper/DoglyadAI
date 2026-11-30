package com.medical.doglyad.ai.module.patientconsent

class PatientConsentInitialState
constructor(
    override val isDoNotAskAgain: Boolean = false,
) : PatientConsentStateInterface {
    override fun copy(
        isDoNotAskAgain: Boolean,
    ): PatientConsentInitialState =
        PatientConsentInitialState(
            isDoNotAskAgain,
        )

    override fun equals(
        other: Any?,
    ): Boolean = other is PatientConsentInitialState && isDoNotAskAgain == other.isDoNotAskAgain

    override fun hashCode(): Int = isDoNotAskAgain.hashCode()
}
