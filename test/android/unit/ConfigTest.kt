package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.domain.*
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class ConfigTest constructor() {
    private val json = Json { ignoreUnknownKeys = true }
    private val application =
        json
            .parseToJsonElement(
                checkNotNull(
                        javaClass.getResource(
                            "/response-ru.json",
                        ),
                    )
                    .readText(),
            )
            .jsonObject
            .getValue(
                "application",
            )
            .jsonObject

    @Test
    fun absentAndNullBootstrapFieldsUseTheSameDefaults() {
        val optional =
            setOf(
                "isServiceAvailable",
                "actualVersion",
                "network",
                "ultrasound",
                "history",
            )
        for (document in
            listOf(
                JsonObject(
                    application.filterKeys {
                        it !in optional
                    },
                ),
                JsonObject(
                    application +
                        optional.associateWith { JsonNull },
                ),
            )) {
            val config =
                json.decodeFromJsonElement<
                    ApplicationConfig
                >(
                    document,
                )
            assertFalse(
                config.isServiceAvailable,
            )
            assertEquals(
                Version.default,
                config.actualVersion,
            )
            assertEquals(
                NetworkConfig.default,
                config.network,
            )
            assertEquals(
                UltrasoundConfig.default,
                config.ultrasound,
            )
            assertEquals(
                HistoryConfig.default,
                config.history,
            )
        }
    }

    @Test
    fun requiredSectionsRejectMissingAndNullValues() {
        val required =
            setOf(
                "contactEmail",
                "locale",
                "update",
                "legal",
                "entitlements",
                "scan",
                "scanSpeech",
                "templateAdd",
                "templateEdit",
                "readyMadeTemplateList",
                "workSettings",
                "settingsAI",
            )
        for (key in required) {
            for (document in
                listOf(
                    JsonObject(
                        application - key,
                    ),
                    JsonObject(
                        application + (key to JsonNull),
                    ),
                )) {
                assertThrows(
                    key,
                    SerializationException::class.java,
                ) {
                    json.decodeFromJsonElement<
                        ApplicationConfig
                    >(
                        document,
                    )
                }
            }
        }
    }

    @Test
    fun everyInputLimitMustBePositive() {
        val sections =
            listOf(
                "scan",
                "scanSpeech",
                "templateAdd",
                "templateEdit",
                "readyMadeTemplateList",
                "workSettings",
                "settingsAI",
            )
        for (section in sections) {
            val values =
                application
                    .getValue(
                        section,
                    )
                    .jsonObject
            for (key in values.keys) {
                for (maximum in
                    listOf(
                        0,
                        -1,
                    )) {
                    val document =
                        JsonObject(
                            application +
                                (section to
                                    JsonObject(
                                        values +
                                            (key to
                                                JsonPrimitive(
                                                    maximum,
                                                )),
                                    )),
                        )
                    assertThrows(
                        "$section.$key",
                        SerializationException::class.java,
                    ) {
                        json.decodeFromJsonElement<
                            ApplicationConfig
                        >(
                            document,
                        )
                    }
                }
            }
        }
    }

    @Test
    fun unknownEntitlementsAreIgnoredOnlyAfterTheirValuesAreValidated() {
        val values =
            application
                .getValue(
                    "entitlements",
                )
                .jsonObject
        val document =
            JsonObject(
                application +
                    ("entitlements" to
                        JsonObject(
                            values +
                                ("future" to
                                    values.values.first()),
                        )),
            )
        val expected =
            json.decodeFromJsonElement<ApplicationConfig>(
                application,
            )
        val actual =
            json.decodeFromJsonElement<ApplicationConfig>(
                document,
            )
        assertEquals(
            expected,
            actual,
        )
        val invalid =
            JsonObject(
                application +
                    ("entitlements" to
                        JsonObject(
                            values +
                                ("future" to
                                    JsonPrimitive(
                                        "invalid",
                                    )),
                        )),
            )
        assertThrows(
            SerializationException::class.java,
        ) {
            json.decodeFromJsonElement<ApplicationConfig>(
                invalid,
            )
        }
    }

    @Test
    fun proposalPromptUsesEmptyTextOnlyWhenAbsentOrNull() {
        val source =
            application
                .getValue(
                    "ultrasound",
                )
                .jsonObject
                .getValue(
                    "examinationNeuralModel",
                )
                .jsonObject
        for (document in
            listOf(
                JsonObject(
                    source - "proposalPrompt",
                ),
                JsonObject(
                    source + ("proposalPrompt" to JsonNull),
                ),
            )) {
            assertEquals(
                "",
                json
                    .decodeFromJsonElement<
                        UltrasoundExaminationNeuralModelConfig
                    >(
                        document,
                    )
                    .proposalPrompt,
            )
        }
        assertThrows(
            SerializationException::class.java,
        ) {
            json.decodeFromJsonElement<
                UltrasoundExaminationNeuralModelConfig
            >(
                JsonObject(
                    source +
                        ("proposalPrompt" to
                            JsonArray(
                                emptyList(),
                            )),
                ),
            )
        }
    }

    @Test
    fun serverValuesSurviveEncodingAndDecoding() {
        val config =
            json.decodeFromJsonElement<ApplicationConfig>(
                application,
            )
        assertEquals(
            config,
            json.decodeFromJsonElement<ApplicationConfig>(
                json.encodeToJsonElement(
                    config,
                ),
            ),
        )
    }
}
