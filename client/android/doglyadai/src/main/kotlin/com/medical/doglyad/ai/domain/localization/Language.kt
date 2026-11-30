package com.medical.doglyad.ai.domain

import java.util.Locale

class Language
constructor(
    localeConfig: LocaleConfig,
    preferredLanguageIdentifiers: List<String>,
) {
    val currentCode: String =
        preferredLanguageIdentifiers
            .asSequence()
            .map {
                Locale.forLanguageTag(
                        it.replace(
                            '_',
                            '-',
                        ),
                    )
                    .language
            }
            .firstOrNull { it in localeConfig.codes } ?: localeConfig.defaultCode
    val currentLocale: Locale =
        Locale.forLanguageTag(
            currentCode,
        )
}
