package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.application.l10n.*
import com.medical.doglyad.ai.domain.*
import kotlinx.serialization.json.*
import org.junit.Assert.*
import org.junit.Test

class LocalizationContractTest constructor() {
    private val json = Json { ignoreUnknownKeys = true }

    private fun strings(
        locale: String,
    ): Map<String, String> =
        json.decodeFromString(
            checkNotNull(
                    javaClass.getResource(
                        "/strings-$locale.json",
                    ),
                )
                .readText(),
        )

    @Test
    fun allKeysExistInBothBackendCatalogs() {
        for (locale in
            listOf(
                "ru",
                "en",
            )) {
            val catalog =
                strings(
                    locale,
                )
            assertTrue(
                L10NKey.entries.all {
                    !catalog[it.name].isNullOrBlank()
                },
            )
            assertEquals(
                catalog.keys,
                L10NKey.entries.map { it.name }.toSet(),
            )
        }
    }

    @Test
    fun localizationKeysAreSorted() =
        assertEquals(
            L10NKey.entries.map { it.name }.sorted(),
            L10NKey.entries.map { it.name },
        )

    @Test
    fun catalogOwnsItsSnapshotAndSubstitutionPreservesUnknownAndEscapedPlaceholders() {
        val values =
            strings(
                    "ru",
                )
                .toMutableMap()
        values["aboutVersionLabel"] = "{description} {{count}} {unknown} {count}"
        val l10n =
            L10N(
                Localization(
                    "ru",
                    values,
                    json.decodeFromString<VoiceLocalization>(
                        checkNotNull(
                                javaClass.getResource(
                                    "/voice-ru.json",
                                ),
                            )
                            .readText(),
                    ),
                ),
            )
        values["aboutVersionLabel"] = "changed after initialization"
        assertEquals(
            "%s $1 {count} {{count}} {unknown} 3",
            l10n.resource(
                L10NKey.aboutVersionLabel,
                mapOf(
                    L10NParameter.description to
                        "%s $1 {count}",
                    L10NParameter.count to "3",
                ),
            ),
        )
        assertEquals(
            L10NParameter.entries.map { it.name }.sorted(),
            L10NParameter.entries.map { it.name },
        )
    }

    @Test
    fun blankKeyProducesTheExactTypedErrorWithoutCatalogContent() {
        val values =
            strings(
                    "en",
                )
                .toMutableMap()
        values[L10NKey.aboutVersionLabel.name] = " \n\t "
        try {
            L10N(
                Localization(
                    "en",
                    values,
                    json.decodeFromString<VoiceLocalization>(
                        checkNotNull(
                                javaClass.getResource(
                                    "/voice-en.json",
                                ),
                            )
                            .readText(),
                    ),
                ),
            )
            fail(
                "Blank required text must reject the catalog",
            )
        } catch (
        error: L10NError.MissingKey,
        ) {
            assertEquals(
                L10NKey.aboutVersionLabel,
                error.key,
            )
            assertNull(
                error.message,
            )
        }
    }

    @Test
    fun insertedClinicalTextIsNotInterpretedAsTemplate() {
        val keys =
            strings(
                    "ru",
                )
                .toMutableMap()
        keys["aboutVersionLabel"] = "{description} {count}"
        val l10n =
            L10N(
                Localization(
                    "ru",
                    keys,
                    json.decodeFromString<VoiceLocalization>(
                        checkNotNull(
                                javaClass.getResource(
                                    "/voice-ru.json",
                                ),
                            )
                            .readText(),
                    ),
                ),
            )
        assertEquals(
            "{count} 2",
            l10n.text(
                L10NKey.aboutVersionLabel,
                mapOf(
                    L10NParameter.description to "{count}",
                    L10NParameter.count to "2",
                ),
            ),
        )
    }

    @Test(
        expected = L10NError.MissingKey::class,
    )
    fun missingRequiredKeyRejectsCatalog() {
        L10N(
            Localization(
                "ru",
                emptyMap(),
                json.decodeFromString<VoiceLocalization>(
                    checkNotNull(
                            javaClass.getResource(
                                "/voice-ru.json",
                            ),
                        )
                        .readText(),
                ),
            ),
        )
    }

    @Test
    fun actualBackendConfigDecodes() {
        val config =
            json.decodeFromJsonElement<ApplicationConfig>(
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
                    ),
            )
        assertTrue(
            config.scan.patientNameMaxLength > 0,
        )
        assertEquals(
            300.0,
            config.network.timeoutIntervalForRequest,
            0.0,
        )
        assertTrue(
            config.entitlements.containsKey(
                SubscriptionType.pro,
            ),
        )
    }
}
