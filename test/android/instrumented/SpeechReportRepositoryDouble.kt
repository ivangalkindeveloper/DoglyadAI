package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.domain.UltrasoundAudioParseResponse
import com.medical.doglyad.ai.repository.UltrasoundReportRepositoryInterface

class SpeechReportRepositoryDouble
constructor(
    private val repository:
        UltrasoundReportRepositoryInterface,
    private val response: UltrasoundAudioParseResponse,
) : UltrasoundReportRepositoryInterface by repository {
    var audioRequests = 0

    override suspend fun parseAudio(
        audio: ByteArray,
        selectedNeuralModelId: String,
        examinationTypeId: String,
    ): UltrasoundAudioParseResponse {
        audioRequests++
        return response
    }
}
