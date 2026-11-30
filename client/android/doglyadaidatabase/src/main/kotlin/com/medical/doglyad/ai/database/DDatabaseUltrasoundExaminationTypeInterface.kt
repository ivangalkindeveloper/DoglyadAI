package com.medical.doglyad.ai.database

interface DDatabaseUltrasoundExaminationTypeInterface {
    suspend fun getSelectedUltrasoundExaminationTypeId(): String?

    suspend fun setSelectedUltrasoundExaminationTypeId(
        value: String,
    )

    suspend fun getRecentUltrasoundExaminationTypeIds(): List<String>

    suspend fun setRecentUltrasoundExaminationTypeIds(
        values: List<String>,
    )
}
