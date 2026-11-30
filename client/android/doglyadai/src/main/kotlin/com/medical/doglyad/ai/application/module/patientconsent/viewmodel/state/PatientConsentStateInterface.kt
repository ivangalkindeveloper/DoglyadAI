package com.medical.doglyad.ai.module.patientconsent

interface PatientConsentStateInterface {
    val isDoNotAskAgain: Boolean

    fun copy(
        isDoNotAskAgain: Boolean = this.isDoNotAskAgain,
    ): PatientConsentInitialState
}
