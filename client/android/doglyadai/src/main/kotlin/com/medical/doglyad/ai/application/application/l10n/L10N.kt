package com.medical.doglyad.ai.application.l10n

import com.medical.doglyad.ai.domain.Localization

class L10N
constructor(
    localization: Localization,
) {
    val locale: java.util.Locale =
        java.util.Locale.forLanguageTag(
            localization.code,
        )

    val voice: com.medical.doglyad.ai.domain.VoiceLocalization = localization.voice
    private val strings: Map<L10NKey, String> =
        L10NKey.entries.associateWith { key ->
            localization.strings[key.name]?.takeUnless { it.isBlank() }
                ?: throw L10NError.MissingKey(
                    key,
                )
        }

    operator fun get(
        key: L10NKey,
    ): String =
        resource(
            key,
        )

    fun text(
        key: L10NKey,
        values: Map<L10NParameter, String> = emptyMap(),
    ): String {
        val template =
            strings.getValue(
                key,
            )
        if (values.isEmpty()) return template
        return placeholderExpression.replace(
            template,
        ) { match ->
            val parameter = L10NParameter.entries.firstOrNull { it.name == match.groupValues[1] }
            parameter?.let { values[it] } ?: match.value
        }
    }

    fun resource(
        key: L10NKey,
        values: Map<L10NParameter, String> = emptyMap(),
    ): String =
        text(
            key,
            values,
        )

    fun forGender(
        gender: com.medical.doglyad.ai.domain.PatientGender,
    ): String =
        when (gender) {
            com.medical.doglyad.ai.domain.PatientGender.male -> this[L10NKey.scanGenderMaleLabel]
            com.medical.doglyad.ai.domain.PatientGender.female ->
                this[L10NKey.scanGenderFemaleLabel]
        }

    companion object {
        private val placeholderExpression =
            Regex(
                "(?<!\\{)\\{([A-Za-z][A-Za-z0-9]*)\\}(?!\\})",
            )
    }
}

val LocalL10N =
    androidx.compose.runtime.staticCompositionLocalOf<L10N> {
        error(
            "The application provides its backend localization catalog",
        )
    }
