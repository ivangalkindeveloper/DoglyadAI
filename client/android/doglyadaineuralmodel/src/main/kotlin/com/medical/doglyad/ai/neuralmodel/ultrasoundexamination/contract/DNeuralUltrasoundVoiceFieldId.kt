package com.medical.doglyad.ai.neuralmodel

import kotlinx.serialization.Serializable

@Serializable
enum class DNeuralUltrasoundVoiceFieldId
constructor(
    val wireValue: String,
) {
    examinationNumber(
        "examination_number",
    ),
    patientName(
        "patient_name",
    ),
    patientGender(
        "patient_gender",
    ),
    patientDateOfBirth(
        "patient_date_of_birth",
    ),
    patientHeightCM(
        "patient_height_cm",
    ),
    patientWeightKG(
        "patient_weight_kg",
    ),
    patientComplaints(
        "patient_complaints",
    ),
    examinationDescription(
        "examination_description",
    ),
    isPatientPreparedForExamination(
        "is_patient_prepared_for_examination",
    );

    val isPatientDateOfBirth: Boolean
        get() = this == patientDateOfBirth

    val isPatientComplaints: Boolean
        get() = this == patientComplaints

    val isExaminationDescription: Boolean
        get() = this == examinationDescription

    val isExaminationNumber: Boolean
        get() = this == examinationNumber

    companion object {
        fun fromWireValue(
            wireValue: String,
        ): DNeuralUltrasoundVoiceFieldId? = entries.firstOrNull { it.wireValue == wireValue }
    }
}
