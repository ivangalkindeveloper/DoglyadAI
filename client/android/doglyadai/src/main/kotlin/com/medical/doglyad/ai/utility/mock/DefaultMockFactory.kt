package com.medical.doglyad.ai.utility.mock

import com.medical.doglyad.ai.application.l10n.*

class DefaultMockFactory constructor() : MockFactoryInterface {
    override val examinationTypeId = "thyroidGland"

    override fun fillPatientComplaints(
        l10n: L10N,
    ): String = l10n[L10NKey.scanDevelopmentPatientComplaintsDescription]

    override fun fillExaminationDescription(
        l10n: L10N,
    ): String = l10n[L10NKey.scanDevelopmentExaminationDescription]
}
