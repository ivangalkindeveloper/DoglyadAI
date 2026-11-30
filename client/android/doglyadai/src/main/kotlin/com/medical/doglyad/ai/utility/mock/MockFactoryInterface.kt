package com.medical.doglyad.ai.utility.mock

import com.medical.doglyad.ai.application.l10n.L10N

interface MockFactoryInterface {
    val examinationTypeId: String

    fun fillPatientComplaints(
        l10n: L10N,
    ): String

    fun fillExaminationDescription(
        l10n: L10N,
    ): String
}
