package com.medical.doglyad.ai.database

import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationDataDB
constructor(
    val ultrasoundExaminationTypeId: String,
    val photos: List<UltrasoundExaminationScanPhotoDB> =
        emptyList(),
    val examinationNumber: String,
    val patientName: String,
    val patientGenderRawValue: String,
    val patientDateOfBirth: String,
    val patientHeight: Double?,
    val patientWeight: Double?,
    val patientComplaints: String?,
    val examinationDescription: String,
    val isPatientPreparedForExamination: Boolean,
    val isPatientConsent: Boolean,
)
