package com.medical.doglyad.ai.neuralmodel

import com.medical.doglyad.ai.neuralmodel.DNeuralUltrasoundDictationLocalizationKey as Key
import com.medical.doglyad.ai.neuralmodel.DNeuralUltrasoundVoiceFieldId.*
import java.util.Locale

class DNeuralUltrasoundProposalProcessor
constructor(
    private val request:
        DNeuralUltrasoundDictationParseRequest,
) {
    private val labeled =
        DNeuralUltrasoundDictationLabeledFormParser.parse(
            request,
        )
    private val explicit =
        DNeuralUltrasoundDictationExplicitFactsExtractor
            .extract(
                request,
            )

    val deterministic: DNeuralUltrasoundDictationProposal
        get() =
            reconcile(
                null,
            )

    fun process(
        generated:
            DNeuralUltrasoundProposalGenerationResponse,
        source: DNeuralDictationProposalSource,
    ): DNeuralUltrasoundDictationProposal =
        reconcile(
            validate(
                generated,
                request,
                source,
            ),
        )

    private fun reconcile(
        generated: DNeuralUltrasoundDictationProposal?,
    ): DNeuralUltrasoundDictationProposal =
        DNeuralUltrasoundDictationProposalReconciler
            .reconcile(
                request,
                labeled,
                explicit,
                generated,
            )

    companion object {
        fun validate(
            generated:
                DNeuralUltrasoundProposalGenerationResponse,
            request: DNeuralUltrasoundDictationParseRequest,
            source: DNeuralDictationProposalSource =
                DNeuralDictationProposalSource.localModel,
        ): DNeuralUltrasoundDictationProposal {
            val localization = request.localization
            val seen = mutableSetOf<DNeuralUltrasoundVoiceFieldId>()
            val verified = mutableListOf<DNeuralUltrasoundVoiceFieldProposal>()
            for (item in generated.proposals) {
                if (item.fieldId !in request.allowedFields)
                    throw DNeuralUltrasoundDictationProposalError
                        .fieldNotAllowed(
                            item.fieldId,
                        )
                if (
                    !seen.add(
                        item.fieldId,
                    )
                )
                    throw DNeuralUltrasoundDictationProposalError
                        .duplicateField(
                            item.fieldId,
                        )
                val sourceQuote =
                    verbatimQuote(
                        item.sourceQuote,
                        request.text,
                        request.locale,
                    ) ?: continue
                val value: DNeuralVoiceFieldValue
                val isDateCorrected: Boolean
                try {
                    val generatedValue =
                        DNeuralVoiceFieldValue.parse(
                            item.fieldId,
                            normalizedValue(
                                item.value,
                                item.fieldId,
                                request.locale,
                                localization,
                            ),
                            request.locale,
                            localization,
                        )
                    val spokenDate =
                        if (
                            item.fieldId.isPatientDateOfBirth &&
                                generatedValue is DNeuralVoiceFieldValue.Date
                        )
                            DNeuralUltrasoundDictationSpokenBirthDate
                                .parse(
                                    sourceQuote,
                                    request.locale,
                                    localization,
                                )
                        else null
                    if (spokenDate != null && generatedValue is DNeuralVoiceFieldValue.Date) {
                        value =
                            DNeuralVoiceFieldValue.Date(
                                spokenDate,
                            )
                        isDateCorrected = spokenDate != generatedValue.value
                    } else {
                        value = generatedValue
                        isDateCorrected = false
                    }
                } catch (
                    error:
                        DNeuralUltrasoundDictationProposalError,
                ) {
                    if (error.code == DNeuralUltrasoundDictationProposalError.Code.invalidValue)
                        continue
                    throw error
                }
                val warnings =
                    DNeuralUltrasoundDictationProposalValidator
                        .warnings(
                            item.fieldId,
                            value,
                            sourceQuote,
                            request,
                        )
                        .toMutableList()
                if (isDateCorrected && DNeuralVoiceProposalWarning.ambiguousDictation !in warnings)
                    warnings.add(
                        DNeuralVoiceProposalWarning
                            .ambiguousDictation,
                    )
                if (
                    lacksFieldEvidence(
                        item.fieldId,
                        value,
                        warnings,
                        sourceQuote,
                        request,
                    )
                )
                    continue
                verified.add(
                    DNeuralUltrasoundVoiceFieldProposal(
                        item.fieldId,
                        value,
                        sourceQuote,
                        if (
                            (item.fieldId.isPatientComplaints ||
                                item.fieldId.isExaminationDescription) && warnings.isNotEmpty()
                        )
                            DNeuralVoiceFieldAccuracy.questionable
                        else item.accuracy,
                        warnings,
                    ),
                )
            }
            return DNeuralUltrasoundDictationProposal(
                source,
                verified,
            )
        }

        private fun verbatimQuote(
            proposed: String,
            text: String,
            locale: Locale,
        ): String? {
            if (proposed.isBlank()) return null
            if (
                text.contains(
                    proposed,
                )
            )
                return proposed
            val literal = proposed.trim().trimEnd { it in ".,;:!?" }
            if (literal.isEmpty()) return null
            val expression =
                Regex(
                    Regex.escape(
                        literal,
                    ),
                    RegexOption.IGNORE_CASE,
                )
            val matches =
                expression
                    .findAll(
                        text,
                    )
                    .take(
                        2,
                    )
                    .toList()
            return matches.singleOrNull()?.value
        }

        private fun normalizedValue(
            value: String,
            fieldId: DNeuralUltrasoundVoiceFieldId,
            locale: Locale,
            localization:
                DNeuralUltrasoundDictationLocalization,
        ): String =
            when (fieldId) {
                examinationNumber ->
                    DNeuralSpokenDigitSequence.parse(
                        value,
                        locale,
                        localization.numbers,
                    ) ?: value
                examinationDescription ->
                    DNeuralUltrasoundDictationNumericCorrection
                        .apply(
                            DNeuralUltrasoundDictationObservationCue
                                .removeFraming(
                                    value,
                                    localization,
                                ),
                            localization,
                        )
                patientHeightCM,
                patientWeightKG ->
                    DNeuralSpokenCardinal.parse(
                            value,
                            locale,
                            localization.numbers,
                        )
                        ?.toString() ?: value
                patientComplaints ->
                    Regex(
                            """^\s*(?:${DNeuralUltrasoundDictationSectionCue.complaint(localization)})\s*[:,—-]?\s+""",
                            RegexOption.IGNORE_CASE,
                        )
                        .replace(
                            value,
                            "",
                        )
                patientName,
                patientGender,
                patientDateOfBirth,
                isPatientPreparedForExamination -> value
            }

        private fun lacksFieldEvidence(
            fieldId: DNeuralUltrasoundVoiceFieldId,
            value: DNeuralVoiceFieldValue,
            warnings: List<DNeuralVoiceProposalWarning>,
            sourceQuote: String,
            request: DNeuralUltrasoundDictationParseRequest,
        ): Boolean {
            val localization = request.localization
            return when (fieldId) {
                examinationNumber -> DNeuralVoiceProposalWarning.identifierMismatch in warnings
                patientName -> {
                    val name = (value as? DNeuralVoiceFieldValue.Text)?.value ?: return true
                    DNeuralVoiceProposalWarning.textChanged in warnings ||
                        DNeuralVoiceGender
                            .isIsolatedSpokenWord(
                                name,
                                localization,
                            ) ||
                        !hasPatientCue(
                            name,
                            sourceQuote,
                            request,
                        )
                }
                patientGender -> DNeuralVoiceProposalWarning.genderUnverified in warnings
                patientDateOfBirth ->
                    DNeuralVoiceProposalWarning.dateUnverified in warnings &&
                        DNeuralUltrasoundDictationTextFacts(
                                sourceQuote,
                                request.locale,
                                localization,
                            )
                            .tokens
                            .none {
                                localization.matches(
                                    Key.birthEvidence,
                                    it,
                                )
                            }
                patientHeightCM ->
                    DNeuralVoiceProposalWarning.unitMismatch in warnings ||
                        !hasDirectCue(
                            sourceQuote,
                            request,
                            localization.pattern(
                                Key.directHeightCue,
                            ),
                        )
                patientWeightKG ->
                    DNeuralVoiceProposalWarning.unitMismatch in warnings ||
                        !hasDirectCue(
                            sourceQuote,
                            request,
                            localization.pattern(
                                Key.directWeightCue,
                            ),
                        )
                examinationDescription -> {
                    if (
                        DNeuralUltrasoundDictationProfileEvidence
                            .containsOnlyProfile(
                                sourceQuote,
                                request.locale,
                                localization,
                            ) ||
                            isPatientIdentityQuote(
                                sourceQuote,
                                localization,
                            ) ||
                            Regex(
                                    localization.pattern(
                                        Key
                                            .absentComplaintQuote,
                                    ),
                                )
                                .containsMatchIn(
                                    sourceQuote,
                                )
                    )
                        return true
                    Regex(
                            """^\s*(?:${DNeuralUltrasoundDictationSectionCue.complaint(localization)})""",
                            RegexOption.IGNORE_CASE,
                        )
                        .containsMatchIn(
                            sourceQuote,
                        ) &&
                        !Regex(
                                DNeuralUltrasoundDictationObservationCue
                                    .pattern(
                                        localization,
                                    ),
                                RegexOption.IGNORE_CASE,
                            )
                            .containsMatchIn(
                                sourceQuote,
                            ) &&
                        DNeuralUltrasoundDictationTextFacts(
                                sourceQuote,
                                request.locale,
                                localization,
                            )
                            .units
                            .isEmpty()
                }
                patientComplaints -> {
                    if (
                        Regex(
                                DNeuralUltrasoundDictationSectionCue
                                    .complaint(
                                        localization,
                                    ),
                                RegexOption.IGNORE_CASE,
                            )
                            .containsMatchIn(
                                sourceQuote,
                            )
                    )
                        return false
                    if (
                        Regex(
                                """^\s*(?:${DNeuralUltrasoundDictationObservationCue.pattern(localization)})""",
                                RegexOption.IGNORE_CASE,
                            )
                            .containsMatchIn(
                                sourceQuote,
                            )
                    )
                        return true
                    isPatientIdentityQuote(
                        sourceQuote,
                        localization,
                    )
                }
                isPatientPreparedForExamination -> {
                    val isPrepared =
                        (value as? DNeuralVoiceFieldValue.Boolean)?.value ?: return true
                    val statement =
                        DNeuralUltrasoundPatientReadiness
                            .parse(
                                request.text,
                                localization,
                            ) ?: return true
                    val quote =
                        DNeuralUltrasoundPatientReadiness
                            .parse(
                                sourceQuote,
                                localization,
                            ) ?: return true
                    statement.first != isPrepared || quote.first != isPrepared
                }
            }
        }

        private fun isPatientIdentityQuote(
            quote: String,
            localization:
                DNeuralUltrasoundDictationLocalization,
        ): Boolean =
            Regex(
                    localization.pattern(
                        Key.patientIdentityQuote,
                    ),
                )
                .containsMatchIn(
                    quote,
                )

        private fun hasPatientCue(
            name: String,
            sourceQuote: String,
            request: DNeuralUltrasoundDictationParseRequest,
        ): Boolean {
            val quoteIndex =
                request.text.indexOf(
                    sourceQuote,
                )
            val nameIndex =
                sourceQuote.indexOf(
                    name,
                    ignoreCase = true,
                )
            if (quoteIndex < 0 || nameIndex < 0) return false
            val precedingText =
                graphemeSuffix(
                    request.text.substring(
                        0,
                        quoteIndex,
                    ),
                    40,
                )
            return Regex(
                    request.localization.pattern(
                        Key.patientNameCue,
                    ),
                )
                .containsMatchIn(
                    precedingText +
                        sourceQuote.substring(
                            0,
                            nameIndex,
                        ),
                )
        }

        private fun hasDirectCue(
            quote: String,
            request: DNeuralUltrasoundDictationParseRequest,
            pattern: String,
        ): Boolean {
            if (
                Regex(
                        pattern,
                        RegexOption.IGNORE_CASE,
                    )
                    .containsMatchIn(
                        quote,
                    )
            )
                return true
            val index =
                request.text.indexOf(
                    quote,
                )
            if (
                index < 0 ||
                    request.text.indexOf(
                        quote,
                        index + quote.length,
                    ) >= 0
            )
                return false
            val prefix =
                graphemeSuffix(
                    request.text.substring(
                        0,
                        index,
                    ),
                    60,
                )
            return Regex(
                    pattern +
                        request.localization.pattern(
                            Key.directMeasurementSuffix,
                        ),
                    RegexOption.IGNORE_CASE,
                )
                .containsMatchIn(
                    prefix,
                )
        }

        private fun graphemeSuffix(
            text: String,
            count: Int,
        ): String =
            Regex(
                    """\X""",
                )
                .findAll(
                    text,
                )
                .map { it.value }
                .toList()
                .takeLast(
                    count,
                )
                .joinToString(
                    "",
                )
    }
}
