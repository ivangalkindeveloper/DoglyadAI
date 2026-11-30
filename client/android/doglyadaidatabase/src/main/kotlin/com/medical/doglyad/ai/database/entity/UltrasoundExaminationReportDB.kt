package com.medical.doglyad.ai.database

import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationReportDB
constructor(
    val id: String = java.util.UUID.randomUUID().toString(),
    val date: String,
    val settingsAI: SettingsAIDB,
    val examinationData: UltrasoundExaminationDataDB,
    val actualModelReport:
        UltrasoundExaminationModelReportDB,
    val previousModelReports:
        List<UltrasoundExaminationModelReportDB>,
)
