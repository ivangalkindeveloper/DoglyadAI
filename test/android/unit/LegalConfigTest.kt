package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.domain.*
import java.time.Instant
import kotlinx.serialization.SerializationException
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class LegalConfigTest constructor() {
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
    fun applicationUsesOneLegalObjectAndPreservesServerValues() {
        val config =
            json.decodeFromJsonElement<ApplicationConfig>(
                application,
            )
        val legal =
            application
                .getValue(
                    "legal",
                )
                .jsonObject
        assertEquals(
            Instant.parse(
                legal
                    .getValue(
                        "legalDate",
                    )
                    .jsonPrimitive
                    .content,
            ),
            Instant.parse(
                config.legal.legalDate,
            ),
        )
        assertEquals(
            legal
                .getValue(
                    "privacyPolicyUrl",
                )
                .jsonPrimitive
                .content,
            config.legal.privacyPolicyUrl,
        )
        assertEquals(
            legal
                .getValue(
                    "termsAndConditionsUrl",
                )
                .jsonPrimitive
                .content,
            config.legal.termsAndConditionsUrl,
        )
        val encoded =
            json
                .parseToJsonElement(
                    json.encodeToString(
                        config,
                    ),
                )
                .jsonObject
        assertEquals(
            legal,
            encoded.getValue(
                "legal",
            ),
        )
        assertFalse(
            encoded.keys.any {
                it in
                    setOf(
                        "legalDate",
                        "privacyPolicyUrl",
                        "termsAndConditionsUrl",
                    )
            },
        )
        assertEquals(
            setOf(
                "ruStoreUpdateUrl",
                "googlePlayUpdateUrl",
            ),
            encoded
                .getValue(
                    "update",
                )
                .jsonObject
                .keys,
        )
    }

    @Test
    fun legalSectionAndAllItsFieldsAreRequiredWithoutTopLevelFallbacks() {
        val legal =
            application
                .getValue(
                    "legal",
                )
                .jsonObject
        val previousSchema =
            JsonObject(
                application.filterKeys { it != "legal" } +
                    legal,
            )
        assertThrows(
            SerializationException::class.java,
        ) {
            json.decodeFromJsonElement<ApplicationConfig>(
                previousSchema,
            )
        }
        for (key in legal.keys) {
            val incomplete =
                JsonObject(
                    application +
                        ("legal" to
                            JsonObject(
                                legal.filterKeys {
                                    it != key
                                },
                            )),
                )
            assertThrows(
                SerializationException::class.java,
            ) {
                json.decodeFromJsonElement<
                    ApplicationConfig
                >(
                    incomplete,
                )
            }
        }
    }
}
