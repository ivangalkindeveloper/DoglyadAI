package com.medical.doglyad.ai.neuralmodel

import com.medical.doglyad.ai.neuralmodel.DNeuralUltrasoundDictationLocalizationKey as Key
import com.medical.doglyad.ai.neuralmodel.DNeuralUltrasoundVoiceFieldId.*
import java.time.LocalDate
import java.util.Locale

object DNeuralUltrasoundDictationExplicitFactsExtractor {
    private data class DNeuralUltrasoundFactMatch
    constructor(
        val quote: String,
        val value: String,
    )

    fun extract(
        request: DNeuralUltrasoundDictationParseRequest,
    ): List<DNeuralUltrasoundVoiceFieldProposal> {
        val localization = request.localization
        val text = request.text
        val locale = request.locale
        val fields = mutableListOf<DNeuralUltrasoundVoiceFieldProposal>()
        DNeuralUltrasoundPatientReadiness.parse(
                text,
                localization,
            )
            ?.let {
                append(
                    isPatientPreparedForExamination,
                    DNeuralVoiceFieldValue.Boolean(
                        it.first,
                    ),
                    it.second,
                    fields,
                    request,
                )
            }
        val digit =
            localization.pattern(
                Key.identifierDigit,
            )
        val literalIdentifier = """(?:[\p{L}]{1,8}[0-9]+|[\p{L}\p{N}]+(?:[-_/][\p{L}\p{N}]+)+)"""
        val identifierPattern =
            """(?<![\p{L}\p{N}])""" +
                DNeuralUltrasoundDictationIdentifierCue
                    .pattern(
                        localization,
                    ) +
                localization.pattern(
                    Key.identifierValuePrefix,
                ) +
                "(" +
                literalIdentifier +
                "|" +
                digit +
                """(?:(?:\s*,\s*|\s+)""" +
                digit +
                "){0,7})" +
                localization.pattern(
                    Key.identifierValueSuffix,
                )
        uniqueMatch(
                identifierPattern,
                text,
            )
            ?.let { match ->
                identifier(
                        match.value,
                        locale,
                        localization,
                    )
                    ?.let { identifier ->
                        val range =
                            text.indexOf(
                                match.quote,
                            )
                        if (range >= 0) {
                            val nextWord =
                                DNeuralUltrasoundDictationTextFacts
                                    .matches(
                                        """^\s*([\p{L}]+)""",
                                        text.substring(
                                            range +
                                                match.quote
                                                    .length,
                                        ),
                                    )
                                    .firstOrNull()
                                    ?.trim()
                                    ?.lowercase(
                                        locale,
                                    )
                            if (
                                nextWord?.let {
                                    DNeuralDictationUnit
                                        .fromWord(
                                            it,
                                            localization,
                                        )
                                } == null
                            )
                                append(
                                    examinationNumber,
                                    DNeuralVoiceFieldValue
                                        .Text(
                                            identifier,
                                        ),
                                    match.quote,
                                    fields,
                                    request,
                                )
                        }
                    }
            }
        firstUniqueMatch(
                localization.namePatterns,
                text,
            )
            ?.let { match ->
                if (
                    listOf(
                            Key.patientPreparedEvidence,
                            Key.patientUnpreparedEvidence,
                        )
                        .none {
                            localization.matches(
                                it,
                                match.quote,
                            )
                        }
                )
                    append(
                        patientName,
                        DNeuralVoiceFieldValue.Text(
                            match.value,
                        ),
                        match.quote,
                        fields,
                        request,
                    )
            }
        firstUniqueMatch(
                localization.genderPatterns,
                text,
            )
            ?.let { match ->
                val gender =
                    DNeuralVoiceGender.fromSpokenWord(
                        match.value,
                        localization,
                    ) ?: return fields
                append(
                    patientGender,
                    DNeuralVoiceFieldValue.Gender(
                        gender,
                    ),
                    match.quote,
                    fields,
                    request,
                )
            }
        val dateMatch =
            uniqueMatch(
                localization.pattern(
                    Key.compactBirthFact,
                ),
                text,
            )
                ?: uniqueMatch(
                    localization.pattern(
                        Key.isoBirthFact,
                    ),
                    text,
                )
                ?: uniqueMatch(
                    localization.pattern(
                        Key.namedBirthFact,
                    ),
                    text,
                )
                ?: uniqueMatch(
                    localization.pattern(
                        Key.birthDateFact,
                    ),
                    text,
                )
        dateMatch?.let { match ->
            val quote = if (localization.isBirthEvidenceValueUsed) match.value else match.quote
            date(
                    match.value,
                    quote,
                    locale,
                    localization,
                )
                ?.let {
                    append(
                        patientDateOfBirth,
                        DNeuralVoiceFieldValue.Date(
                            it,
                        ),
                        quote,
                        fields,
                        request,
                    )
                }
        }
        val cardinal = """([0-9]+(?:[.,][0-9]+)?|[\p{L}\p{N}-]+(?:\s+[\p{L}\p{N}-]+){0,3})"""
        val heightPattern =
            localization.pattern(
                Key.heightFactCue,
            ) +
                cardinal +
                localization.pattern(
                    Key.heightFactUnits,
                )
        val tallPattern =
            localization.pattern(
                Key.tallFactCue,
            ) +
                cardinal +
                localization.pattern(
                    Key.tallFactUnits,
                )
        (uniqueMatch(
                heightPattern,
                text,
            )
                ?: uniqueMatch(
                    tallPattern,
                    text,
                ))
            ?.let { match ->
                number(
                        match.value,
                        locale,
                        localization,
                    )
                    ?.let {
                        append(
                            patientHeightCM,
                            DNeuralVoiceFieldValue.Number(
                                it,
                            ),
                            match.quote,
                            fields,
                            request,
                        )
                    }
            }
        val weightPattern =
            localization.pattern(
                Key.weightFactCue,
            ) +
                cardinal +
                localization.pattern(
                    Key.weightFactUnits,
                )
        (uniqueMatch(
                weightPattern,
                text,
            )
                ?: uniqueMatch(
                    localization.pattern(
                        Key.inWeightFact,
                    ),
                    text,
                ))
            ?.let { match ->
                number(
                        match.value,
                        locale,
                        localization,
                    )
                    ?.let {
                        append(
                            patientWeightKG,
                            DNeuralVoiceFieldValue.Number(
                                it,
                            ),
                            match.quote,
                            fields,
                            request,
                        )
                    }
            }
        val observationCue =
            DNeuralUltrasoundDictationObservationCue.pattern(
                localization,
            )
        val complaintCue =
            DNeuralUltrasoundDictationSectionCue.complaint(
                localization,
            )
        val measurementCue =
            DNeuralUltrasoundDictationSectionCue.measurement(
                localization,
            )
        val recordCue =
            DNeuralUltrasoundDictationFollowingFieldCue
                .recordPattern(
                    localization,
                )
        val patientCue =
            DNeuralUltrasoundDictationFollowingFieldCue
                .patientPattern(
                    localization,
                )
        val complaintPattern =
            complaintCue +
                """\s*[:,—-]?\s+(.+?)(?=\s*(?:""" +
                observationCue +
                "|" +
                localization.pattern(
                    Key.complaintObservationBoundary,
                ) +
                "|" +
                measurementCue +
                "|" +
                recordCue +
                "|" +
                patientCue +
                "|$))"
        uniqueMatch(
                complaintPattern,
                text,
            )
            ?.let { match ->
                val complaint = match.value.trim { it.isWhitespace() || it in ".,;" }
                val isMissingBoundary =
                    Regex(
                            localization.pattern(
                                Key.missingComplaintBoundary,
                            ),
                        )
                        .containsMatchIn(
                            complaint,
                        )
                val isExplicitEndPresent =
                    Regex(
                            observationCue,
                            RegexOption.IGNORE_CASE,
                        )
                        .containsMatchIn(
                            text,
                        )
                if (
                    complaint.isNotEmpty() &&
                        !isMissingBoundary &&
                        (isExplicitEndPresent ||
                            complaint
                                .split(
                                    Regex(
                                        """\p{IsWhite_Space}+""",
                                    ),
                                )
                                .size <= 12)
                )
                    append(
                        patientComplaints,
                        DNeuralVoiceFieldValue.Text(
                            complaint,
                        ),
                        match.quote,
                        fields,
                        request,
                    )
            }
        if (fields.none { it.id.isPatientComplaints })
            uniqueMatch(
                    localization.pattern(
                        Key.absentComplaintFact,
                    ),
                    text,
                )
                ?.let {
                    append(
                        patientComplaints,
                        DNeuralVoiceFieldValue.Text(
                            it.value,
                        ),
                        it.value,
                        fields,
                        request,
                    )
                }
        val observationPattern =
            observationCue +
                """\s*[,.:]?\s*(.+?)(?=\s*(?:""" +
                localization.pattern(
                    Key.observationValueBoundary,
                ) +
                "|" +
                complaintCue +
                "|" +
                measurementCue +
                "|" +
                recordCue +
                "|" +
                patientCue +
                "|$))"
        uniqueMatch(
                observationPattern,
                text,
            )
            ?.let { match ->
                val observed = match.value.trim()
                if (observed.isNotEmpty())
                    append(
                        examinationDescription,
                        DNeuralVoiceFieldValue.Text(
                            DNeuralUltrasoundDictationDescriptionNormalizer
                                .normalize(
                                    observed,
                                    locale,
                                    localization,
                                ),
                        ),
                        match.quote,
                        fields,
                        request,
                    )
            }
        return fields
    }

    private fun append(
        id: DNeuralUltrasoundVoiceFieldId,
        value: DNeuralVoiceFieldValue,
        quote: String,
        fields:
            MutableList<DNeuralUltrasoundVoiceFieldProposal>,
        request: DNeuralUltrasoundDictationParseRequest,
    ) {
        if (id !in request.allowedFields) return
        val warnings =
            DNeuralUltrasoundDictationProposalValidator
                .warnings(
                    id,
                    value,
                    quote,
                    request,
                )
        when (id) {
            examinationNumber ->
                if (DNeuralVoiceProposalWarning.identifierMismatch in warnings) return
            patientGender -> if (DNeuralVoiceProposalWarning.genderUnverified in warnings) return
            patientName,
            patientDateOfBirth,
            patientHeightCM,
            patientWeightKG,
            patientComplaints,
            examinationDescription,
            isPatientPreparedForExamination -> Unit
        }
        fields.add(
            DNeuralUltrasoundVoiceFieldProposal(
                id,
                value,
                quote,
                warnings = warnings,
            ),
        )
    }

    private fun identifier(
        text: String,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ): String? {
        val trimmed = text.trim()
        if (
            Regex(
                    "^[0-9]+$",
                )
                .containsMatchIn(
                    trimmed,
                )
        )
            return trimmed
        if (
            trimmed.any(
                Char::isDigit,
            ) &&
                Regex(
                        """^[\p{L}\p{N}]+(?:[-_/][\p{L}\p{N}]+)*$""",
                    )
                    .containsMatchIn(
                        trimmed,
                    )
        )
            return trimmed
        if (
            Regex(
                    """^[0-9]+(?:\s*,\s*[0-9]+){1,2}$""",
                )
                .containsMatchIn(
                    trimmed,
                )
        ) {
            val digits =
                trimmed.filter(
                    Char::isDigit,
                )
            if (digits.length <= 4) return digits
        }
        return DNeuralSpokenDigitSequence.parse(
            trimmed,
            locale,
            localization.numbers,
        )
    }

    private fun number(
        text: String,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Double? =
        text
            .replace(
                ',',
                '.',
            )
            .toDoubleOrNull()
            ?.takeIf { it.isFinite() && it > 0 }
            ?: DNeuralSpokenCardinal.parse(
                    text,
                    locale,
                    localization.numbers,
                )
                ?.toDouble()

    private fun date(
        text: String,
        quote: String,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ): LocalDate? {
        DNeuralUltrasoundDictationSpokenBirthDate.parse(
                quote,
                locale,
                localization,
            )
            ?.let {
                return it
            }
        val literal =
            Regex(
                    localization.pattern(
                        Key.birthDateTrailingCue,
                    ),
                )
                .replace(
                    text,
                    "",
                )
                .trim()
        val isoDate =
            if (
                Regex(
                        """^(?:19|20)\d{6}$""",
                    )
                    .containsMatchIn(
                        literal,
                    )
            )
                "${literal.take(4)}-${literal.drop(4).take(2)}-${literal.takeLast(2)}"
            else literal
        return try {
            (DNeuralVoiceFieldValue.parse(
                    patientDateOfBirth,
                    isoDate,
                    locale,
                    localization,
                ) as? DNeuralVoiceFieldValue.Date)
                ?.value
        } catch (
        _: DNeuralUltrasoundDictationProposalError,
        ) {
            null
        }
    }

    private fun uniqueMatch(
        pattern: String,
        text: String,
    ): DNeuralUltrasoundFactMatch? {
        val match =
            Regex(
                    pattern,
                    setOf(
                        RegexOption.IGNORE_CASE,
                        RegexOption.DOT_MATCHES_ALL,
                    ),
                )
                .findAll(
                    text,
                )
                .toList()
                .singleOrNull() ?: return null
        val value = match.groups[1]?.value ?: return null
        return DNeuralUltrasoundFactMatch(
            match.value,
            value,
        )
    }

    private fun firstUniqueMatch(
        patterns: List<String>,
        text: String,
    ): DNeuralUltrasoundFactMatch? =
        patterns.firstNotNullOfOrNull {
            uniqueMatch(
                it,
                text,
            )
        }
}
