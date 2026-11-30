package com.medical.doglyad.ai.domain

import com.medical.doglyad.ai.database.*
import com.medical.doglyad.ai.neuralmodel.*
import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundExaminationData
constructor(
    val ultrasoundExaminationTypeId: String,
    val photos: List<UltrasoundExaminationScanPhoto>,
    val examinationNumber: String,
    val patientName: String,
    val patientGender: PatientGender,
    val patientDateOfBirth: String,
    val patientHeight: Double? = null,
    val patientWeight: Double? = null,
    val patientComplaints: String? = null,
    val examinationDescription: String,
    private val isPatientPreparedForExamination: Boolean,
    private val isPatientConsent: Boolean,
) {
    fun toDB(): UltrasoundExaminationDataDB =
        UltrasoundExaminationDataDB(
            ultrasoundExaminationTypeId,
            photos.map { it.toDB() },
            examinationNumber,
            patientName,
            patientGender.name,
            patientDateOfBirth,
            patientHeight,
            patientWeight,
            patientComplaints,
            examinationDescription,
            isPatientPreparedForExamination,
            isPatientConsent,
        )

    companion object {
        fun fromDB(
            db: UltrasoundExaminationDataDB,
        ): UltrasoundExaminationData =
            UltrasoundExaminationData(
                db.ultrasoundExaminationTypeId,
                db.photos.map {
                    UltrasoundExaminationScanPhoto.fromDB(
                        it,
                    )
                },
                db.examinationNumber,
                db.patientName,
                PatientGender.entries.firstOrNull { it.name == db.patientGenderRawValue }
                    ?: PatientGender.male,
                db.patientDateOfBirth,
                db.patientHeight,
                db.patientWeight,
                db.patientComplaints,
                db.examinationDescription,
                db.isPatientPreparedForExamination,
                db.isPatientConsent,
            )
    }
}
