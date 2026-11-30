package com.medical.doglyad.ai.neuralmodel

import com.google.mlkit.genai.schema.annotations.Generable
import kotlinx.serialization.json.*

@Generable
data class DNeuralUltrasoundGeminiNanoProposalItem
constructor(
    val field_id: String,
    val value: String,
    val evidence: String,
    val accuracy: String,
) {
    companion object {
        fun arraySchema(
            localization: DNeuralUltrasoundSchemaLocalization,
        ): JsonObject = buildJsonObject {
            put(
                "type",
                "array",
            )
            putJsonObject(
                "items",
            ) {
                put(
                    "type",
                    "object",
                )
                putJsonObject(
                    "properties",
                ) {
                    for ((name, description) in
                        listOf(
                            "field_id" to
                                localization.fieldId,
                            "value" to localization.value,
                            "evidence" to
                                localization.evidence,
                            "accuracy" to
                                localization.accuracy,
                        )) {
                        putJsonObject(
                            name,
                        ) {
                            put(
                                "type",
                                "string",
                            )
                            put(
                                "description",
                                description,
                            )
                        }
                    }
                }
                putJsonArray(
                    "required",
                ) {
                    listOf(
                            "field_id",
                            "value",
                            "evidence",
                            "accuracy",
                        )
                        .forEach {
                            add(
                                it,
                            )
                        }
                }
            }
        }
    }
}
