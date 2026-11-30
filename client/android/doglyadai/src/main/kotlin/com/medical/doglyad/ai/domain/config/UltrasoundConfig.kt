package com.medical.doglyad.ai.domain

import kotlinx.serialization.Serializable

@Serializable
data class UltrasoundConfig constructor(
    val neuralModel: UltrasoundNeuralModelConfig,
    val examinationNeuralModel: UltrasoundExaminationNeuralModelConfig,
    val scanPhotoMaxNumber: Int,
    val scanPhotoResizeMaxDimension: Double,
    val scanPhotoCompressionQuality: Double,
    val defaultPatientDateOfBirthGap: Int,
) {
    companion object {
        val default = UltrasoundConfig(neuralModel = UltrasoundNeuralModelConfig.default,
examinationNeuralModel = UltrasoundExaminationNeuralModelConfig.default,
scanPhotoMaxNumber = 0, scanPhotoResizeMaxDimension = 0.0,
scanPhotoCompressionQuality = 0.0, defaultPatientDateOfBirthGap = 0)
    }
}
