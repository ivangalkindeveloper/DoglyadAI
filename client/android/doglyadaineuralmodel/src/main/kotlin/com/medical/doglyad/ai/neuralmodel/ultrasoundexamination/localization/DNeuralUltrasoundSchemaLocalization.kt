package com.medical.doglyad.ai.neuralmodel

import kotlinx.serialization.Serializable

@Serializable
data class DNeuralUltrasoundSchemaLocalization
constructor(
    private val patientName: String,
    private val patientGender: String,
    private val patientDateOfBirth: String,
    private val patientHeightCM: String,
    private val patientWeightKG: String,
    private val patientComplaints: String,
    private val examinationDescription: String,
    val fieldId: String,
    val value: String,
    val evidence: String,
    val accuracy: String,
)
