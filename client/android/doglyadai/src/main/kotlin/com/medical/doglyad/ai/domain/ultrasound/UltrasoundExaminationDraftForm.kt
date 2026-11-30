package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.database.*

data class UltrasoundExaminationDraftForm
constructor(
    val examinationNumber: String,
    val patientName: String,
    val patientGender: PatientGender,
    val patientDateOfBirth: String,
    val patientHeightCM: String,
    val patientWeightKG: String,
    val patientComplaints: String,
    val examinationDescription: String,
    val isPatientPreparedForExamination: Boolean,
) {
    fun toDB(
        photos: List<UltrasoundExaminationDraftPhotoDB> =
            emptyList(),
    ): UltrasoundExaminationDraftDB =
        UltrasoundExaminationDraftDB(
            examinationNumber,
            patientName,
            patientGender.name,
            patientDateOfBirth,
            patientHeightCM,
            patientWeightKG,
            patientComplaints,
            examinationDescription,
            isPatientPreparedForExamination,
            photos,
        )

    companion object {
        fun fromDB(
            db: UltrasoundExaminationDraftDB,
        ): UltrasoundExaminationDraftForm =
            UltrasoundExaminationDraftForm(
                db.examinationNumber,
                db.patientName,
                PatientGender.entries.firstOrNull { it.name == db.patientGenderRawValue }
                    ?: PatientGender.male,
                db.patientDateOfBirth,
                db.patientHeightCM,
                db.patientWeightKG,
                db.patientComplaints,
                db.examinationDescription,
                db.isPatientPreparedForExamination,
            )
    }
}
