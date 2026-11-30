package com.medical.doglyad.ai.domain

import kotlinx.serialization.Serializable
import kotlinx.serialization.SerialName
import com.medical.doglyad.ai.neuralmodel.*

@Serializable
data class ScanConfig constructor(
    val examinationNumberMaxLength: Int,
    val patientNameMaxLength: Int,
    val patientHeightCMMaxLength: Int,
    val patientWeightKGMaxLength: Int,
    val patientComplaintsMaxLength: Int,
    val examinationDescriptionMaxLength: Int,
)
