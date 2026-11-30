package com.medical.doglyad.ai.repository

import com.medical.doglyad.ai.domain.*

interface TemplateRepositoryInterface {
    suspend fun getSelectedTemplateId(): String?

    suspend fun setSelectedTemplateId(
        id: String,
    )

    suspend fun clearSelectedTemplateId()

    suspend fun getReadyMadeTemplates(): List<UltrasoundExaminationReadyMadeTemplate>

    suspend fun getTemplates(
        ultrasoundExaminationTypesById:
            Map<String, UltrasoundExaminationType>,
    ): List<UltrasoundExaminationTemplate>

    suspend fun getTemplate(
        id: String,
        ultrasoundExaminationTypesById:
            Map<String, UltrasoundExaminationType>,
    ): UltrasoundExaminationTemplate?

    suspend fun saveTemplate(
        template: UltrasoundExaminationTemplate,
    )

    suspend fun deleteTemplate(
        id: String,
    )
}
