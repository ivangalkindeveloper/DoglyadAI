package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.domain.*
import org.junit.Assert.*
import org.junit.Test

class LanguageTest constructor() {
    @Test
    fun preferredLanguageOrderIgnoresUnsupportedEntriesAndNormalizesRegionAndScript() {
        val config =
            LocaleConfig(
                "en",
                listOf(
                    "ru",
                    "en",
                ),
            )
        assertEquals(
            "ru",
            Language(
                    config,
                    listOf(
                        "fr-FR",
                        "ru-Cyrl-RU",
                        "en-US",
                    ),
                )
                .currentCode,
        )
        assertEquals(
            "en",
            Language(
                    config,
                    listOf(
                        "en_US",
                        "ru-RU",
                    ),
                )
                .currentLocale
                .language,
        )
    }

    @Test
    fun noSupportedPreferenceUsesTheBackendDefault() {
        val config =
            LocaleConfig(
                "ru",
                listOf(
                    "en",
                    "ru",
                ),
            )
        assertEquals(
            "ru",
            Language(
                    config,
                    emptyList(),
                )
                .currentCode,
        )
        assertEquals(
            "ru",
            Language(
                    config,
                    listOf(
                        "",
                        "fr-FR",
                    ),
                )
                .currentLocale
                .language,
        )
    }
}
