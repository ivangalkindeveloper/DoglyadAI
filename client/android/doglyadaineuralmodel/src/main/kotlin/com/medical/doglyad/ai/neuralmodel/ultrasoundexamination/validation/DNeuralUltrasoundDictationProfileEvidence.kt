package com.medical.doglyad.ai.neuralmodel

import java.util.Locale

object DNeuralUltrasoundDictationProfileEvidence {
    private fun labels(
        localization: DNeuralUltrasoundDictationLocalization,
    ): List<Pair<DNeuralUltrasoundVoiceFieldId, String>> =
        listOf(
            DNeuralUltrasoundVoiceFieldId.patientName to
                localization.pattern(
                    DNeuralUltrasoundDictationLocalizationKey
                        .profilePatientName,
                ),
            DNeuralUltrasoundVoiceFieldId.patientDateOfBirth to
                localization.pattern(
                    DNeuralUltrasoundDictationLocalizationKey
                        .profilePatientDateOfBirth,
                ),
            DNeuralUltrasoundVoiceFieldId.patientHeightCM to
                localization.pattern(
                    DNeuralUltrasoundDictationLocalizationKey
                        .profilePatientHeightCM,
                ),
            DNeuralUltrasoundVoiceFieldId.patientWeightKG to
                localization.pattern(
                    DNeuralUltrasoundDictationLocalizationKey
                        .profilePatientWeightKG,
                ),
            DNeuralUltrasoundVoiceFieldId.patientGender to
                localization.pattern(
                    DNeuralUltrasoundDictationLocalizationKey
                        .profilePatientGender,
                ),
            DNeuralUltrasoundVoiceFieldId.examinationNumber to
                localization.pattern(
                    DNeuralUltrasoundDictationLocalizationKey
                        .profileExaminationNumber,
                ),
            DNeuralUltrasoundVoiceFieldId.patientComplaints to
                localization.pattern(
                    DNeuralUltrasoundDictationLocalizationKey
                        .profilePatientComplaints,
                ),
        )

    fun containsOnlyProfile(
        quote: String,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Boolean {
        val labelPattern =
            labels(
                    localization,
                )
                .joinToString(
                    "|",
                ) {
                    "(?:${it.second})"
                }
        val sentences =
            Regex(
                    """[.!?;](?=\s|$)""",
                )
                .replace(
                    quote,
                    "\n",
                )
                .split(
                    '\n',
                )
                .map { it.trim() }
                .filter { it.isNotEmpty() }
        var pendingLabel: String? = null
        for (sentence in sentences) {
            if (
                matches(
                    labelPattern,
                    sentence,
                )
            ) {
                if (pendingLabel != null) return false
                pendingLabel = sentence
            } else {
                val joined = pendingLabel?.let { "$it: $sentence" } ?: sentence
                if (
                    !isProfileSentence(
                        joined,
                        locale,
                        localization,
                    )
                )
                    return false
                pendingLabel = null
            }
        }
        return sentences.isNotEmpty() && pendingLabel == null
    }

    private fun isProfileSentence(
        sentence: String,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Boolean {
        for ((fieldId, label) in
            labels(
                localization,
            )) {
            val prefix =
                Regex(
                        """^(?:$label)(?:\s*[:.,—–-]\s*|\s+)""",
                        RegexOption.IGNORE_CASE,
                    )
                    .find(
                        sentence,
                    ) ?: continue
            val value =
                sentence
                    .substring(
                        prefix.range.last + 1,
                    )
                    .trim()
            return when (fieldId) {
                DNeuralUltrasoundVoiceFieldId.patientName ->
                    Regex(
                            """^\p{Lu}[\p{L}'’\-]*(?:\s+\p{Lu}[\p{L}'’\-]*){0,2}$""",
                        )
                        .matches(
                            value,
                        )
                DNeuralUltrasoundVoiceFieldId.patientDateOfBirth ->
                    try {
                        DNeuralVoiceFieldValue.parse(
                            fieldId,
                            value,
                            locale,
                            localization,
                        )
                        true
                    } catch (
                        _:
                            DNeuralUltrasoundDictationProposalError,
                    ) {
                        false
                    }
                DNeuralUltrasoundVoiceFieldId.patientHeightCM ->
                    matches(
                        localization.pattern(
                            DNeuralUltrasoundDictationLocalizationKey
                                .profileHeight,
                        ),
                        value,
                    )
                DNeuralUltrasoundVoiceFieldId.patientWeightKG ->
                    matches(
                        localization.pattern(
                            DNeuralUltrasoundDictationLocalizationKey
                                .profileWeight,
                        ),
                        value,
                    )
                DNeuralUltrasoundVoiceFieldId.patientGender ->
                    matches(
                        localization.pattern(
                            DNeuralUltrasoundDictationLocalizationKey
                                .profileGender,
                        ),
                        value,
                    )
                DNeuralUltrasoundVoiceFieldId.examinationNumber ->
                    matches(
                        """[\p{L}\p{N}]+(?:[-_/][\p{L}\p{N}]+)*""",
                        value,
                    )
                DNeuralUltrasoundVoiceFieldId.patientComplaints ->
                    matches(
                        localization.pattern(
                            DNeuralUltrasoundDictationLocalizationKey
                                .profileNoComplaints,
                        ),
                        value,
                    )
                DNeuralUltrasoundVoiceFieldId.examinationDescription,
                DNeuralUltrasoundVoiceFieldId.isPatientPreparedForExamination -> false
            }
        }
        return false
    }

    private fun matches(
        pattern: String,
        value: String,
    ): Boolean =
        Regex(
                "^(?:$pattern)$",
                RegexOption.IGNORE_CASE,
            )
            .containsMatchIn(
                value,
            )
}
