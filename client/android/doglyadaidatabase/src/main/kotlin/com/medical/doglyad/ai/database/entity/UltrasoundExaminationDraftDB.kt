package com.medical.doglyad.ai.database

import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationDraftDB
constructor(
    val examinationNumber: String,
    val patientName: String,
    val patientGenderRawValue: String,
    val patientDateOfBirth: String,
    val patientHeightCM: String,
    val patientWeightKG: String,
    val patientComplaints: String,
    val examinationDescription: String,
    val isPatientPreparedForExamination: Boolean,
    val photos: List<UltrasoundExaminationDraftPhotoDB>,
)
