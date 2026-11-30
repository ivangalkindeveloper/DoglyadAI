package com.medical.doglyad.ai.database

interface DDatabaseUltrasoundExaminationTemplateInterface {
    suspend fun getSelectedUltrasoundExaminationTemplateId(): String?

    suspend fun setSelectedUltrasoundExaminationTemplateId(
        value: String,
    )

    suspend fun removeSelectedUltrasoundExaminationTemplateId()
}
