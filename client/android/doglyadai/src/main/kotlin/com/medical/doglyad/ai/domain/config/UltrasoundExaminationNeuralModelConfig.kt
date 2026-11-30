package com.medical.doglyad.ai.domain

import kotlinx.serialization.*
import kotlinx.serialization.json.*

@OptIn(ExperimentalSerializationApi::class)
@KeepGeneratedSerializer
@Serializable(with = UltrasoundExaminationNeuralModelConfig.Serializer::class)
data class UltrasoundExaminationNeuralModelConfig constructor(
    val temperature: Double,
    val maxTokens: Int,
    val maxContextTokens: Int,
    private val prompt: String,
    val proposalPrompt: String,
) {
    companion object {
        val default = UltrasoundExaminationNeuralModelConfig(
            temperature = 0.0, maxTokens = 0, maxContextTokens = 0, prompt = "", proposalPrompt = "",
        )
    }

    object Serializer : JsonTransformingSerializer<UltrasoundExaminationNeuralModelConfig>(generatedSerializer()) {
        override fun transformDeserialize(element: JsonElement): JsonElement {
            val values = element.jsonObject.toMutableMap()
            if (values["proposalPrompt"] == null || values["proposalPrompt"] == JsonNull) {
                values["proposalPrompt"] = JsonPrimitive("")
            }
            return JsonObject(values)
        }
    }
}
