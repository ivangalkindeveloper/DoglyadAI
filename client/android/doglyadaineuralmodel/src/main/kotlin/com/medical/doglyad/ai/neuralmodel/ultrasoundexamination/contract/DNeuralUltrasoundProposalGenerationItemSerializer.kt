package com.medical.doglyad.ai.neuralmodel

import kotlinx.serialization.*
import kotlinx.serialization.descriptors.*
import kotlinx.serialization.encoding.*
import kotlinx.serialization.json.*

object DNeuralUltrasoundProposalGenerationItemSerializer :
    KSerializer<DNeuralUltrasoundProposalGenerationItem> {
    override val descriptor: SerialDescriptor =
        buildClassSerialDescriptor(
            "DNeuralUltrasoundProposalGenerationItem",
        ) {
            element<String>(
                "field_id",
            )
            element<JsonPrimitive>(
                "value",
            )
            element<String>(
                "evidence",
            )
            element<DNeuralVoiceFieldAccuracy>(
                "accuracy",
            )
        }

    override fun deserialize(
        decoder: Decoder,
    ): DNeuralUltrasoundProposalGenerationItem {
        val input =
            decoder as? JsonDecoder
                ?: throw SerializationException(
                    "JSON required",
                )
        val content = input.decodeJsonElement().jsonObject
        val fieldId =
            DNeuralUltrasoundVoiceFieldId.fromWireValue(
                string(
                    content,
                    "field_id",
                ),
            )
                ?: throw SerializationException(
                    "Unknown field ID",
                )
        val rawValue =
            content["value"] as? JsonPrimitive
                ?: throw SerializationException(
                    "Missing field value",
                )
        val value =
            when (fieldId) {
                DNeuralUltrasoundVoiceFieldId.patientHeightCM,
                DNeuralUltrasoundVoiceFieldId.patientWeightKG -> {
                    if (rawValue.isString) rawValue.content
                    else
                        rawValue.doubleOrNull?.takeIf { it.isFinite() }?.toString()
                            ?: throw SerializationException(
                                "Invalid measurement",
                            )
                }
                DNeuralUltrasoundVoiceFieldId.examinationNumber,
                DNeuralUltrasoundVoiceFieldId.patientName,
                DNeuralUltrasoundVoiceFieldId.patientGender,
                DNeuralUltrasoundVoiceFieldId.patientDateOfBirth,
                DNeuralUltrasoundVoiceFieldId.patientComplaints,
                DNeuralUltrasoundVoiceFieldId.examinationDescription,
                DNeuralUltrasoundVoiceFieldId.isPatientPreparedForExamination ->
                    string(
                        content,
                        "value",
                    )
            }
        val accuracy =
            DNeuralVoiceFieldAccuracy.entries.firstOrNull {
                it.name ==
                    string(
                        content,
                        "accuracy",
                    )
            }
                ?: throw SerializationException(
                    "Invalid accuracy",
                )
        return DNeuralUltrasoundProposalGenerationItem(
            fieldId,
            value,
            string(
                content,
                "evidence",
            ),
            accuracy,
        )
    }

    override fun serialize(
        encoder: Encoder,
        value: DNeuralUltrasoundProposalGenerationItem,
    ) {
        val output =
            encoder as? JsonEncoder
                ?: throw SerializationException(
                    "JSON required",
                )
        output.encodeJsonElement(
            buildJsonObject {
                put(
                    "field_id",
                    value.fieldId.wireValue,
                )
                when (value.fieldId) {
                    DNeuralUltrasoundVoiceFieldId.patientHeightCM,
                    DNeuralUltrasoundVoiceFieldId.patientWeightKG ->
                        put(
                            "value",
                            value.value.toDoubleOrNull()?.takeIf { it.isFinite() }
                                ?: throw SerializationException(
                                    "Invalid measurement",
                                ),
                        )
                    DNeuralUltrasoundVoiceFieldId.examinationNumber,
                    DNeuralUltrasoundVoiceFieldId.patientName,
                    DNeuralUltrasoundVoiceFieldId.patientGender,
                    DNeuralUltrasoundVoiceFieldId.patientDateOfBirth,
                    DNeuralUltrasoundVoiceFieldId.patientComplaints,
                    DNeuralUltrasoundVoiceFieldId.examinationDescription,
                    DNeuralUltrasoundVoiceFieldId.isPatientPreparedForExamination ->
                        put(
                            "value",
                            value.value,
                        )
                }
                put(
                    "evidence",
                    value.sourceQuote,
                )
                put(
                    "accuracy",
                    value.accuracy.name,
                )
            },
        )
    }

    private fun string(
        content: JsonObject,
        key: String,
    ): String {
        val value =
            content[key] as? JsonPrimitive
                ?: throw SerializationException(
                    "Missing $key",
                )
        if (!value.isString)
            throw SerializationException(
                "String required for $key",
            )
        return value.content
    }
}
