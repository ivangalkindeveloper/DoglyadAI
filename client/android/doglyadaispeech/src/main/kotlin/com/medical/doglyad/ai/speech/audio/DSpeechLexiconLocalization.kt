package com.medical.doglyad.ai.speech

import kotlinx.serialization.Serializable

@Serializable
data class DSpeechLexiconLocalization
constructor(
    val negationPattern: String,
    val leftSidePattern: String,
    val rightSidePattern: String,
    val literalCharacterReplacements: Map<String, String>,
    val phoneticCharacterReplacements: Map<String, String>,
    val ignoredPhoneticCharacters: String,
    val medicalTermCorrections: Map<String, String>,
    val nonClinicalSuffixPattern: String,
) {
    init {
        for (expression in
            listOf(
                negationPattern,
                leftSidePattern,
                rightSidePattern,
                nonClinicalSuffixPattern,
            )) {
            Regex(
                expression,
                RegexOption.IGNORE_CASE,
            )
        }
        val character =
            Regex(
                "\\X",
            )
        require(
            (phoneticCharacterReplacements + literalCharacterReplacements).all { (key, value) ->
                character.matches(
                    key,
                ) &&
                    character.matches(
                        value,
                    )
            },
        ) {
            "Character mappings must contain single characters"
        }
    }
}
