package com.medical.doglyad.ai.neuralmodel

import com.medical.doglyad.ai.neuralmodel.DNeuralUltrasoundDictationLocalizationKey as Key
import com.medical.doglyad.ai.neuralmodel.DNeuralUltrasoundVoiceFieldId.*
import com.medical.doglyad.ai.neuralmodel.DNeuralVoiceProposalWarning.*
import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.time.LocalDate
import java.time.ZoneOffset
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs

object DNeuralUltrasoundDictationProposalValidator {
    fun warnings(
        fieldId: DNeuralUltrasoundVoiceFieldId,
        value: DNeuralVoiceFieldValue,
        sourceQuote: String,
        request: DNeuralUltrasoundDictationParseRequest,
    ): List<DNeuralVoiceProposalWarning> {
        val localization = request.localization
        val source =
            DNeuralUltrasoundDictationTextFacts(
                sourceQuote,
                request.locale,
                localization,
            )
        val warnings = mutableListOf<DNeuralVoiceProposalWarning>()
        when (fieldId) {
            examinationNumber -> {
                val number =
                    (value as? DNeuralVoiceFieldValue.Text)?.value
                        ?: return listOf(
                            identifierMismatch,
                        )
                if (
                    !hasCitedIdentifier(
                        number,
                        sourceQuote,
                        request.locale,
                        localization,
                    )
                )
                    warnings.add(
                        identifierMismatch,
                    )
            }
            patientName -> {
                val name =
                    (value as? DNeuralVoiceFieldValue.Text)?.value
                        ?: return listOf(
                            textChanged,
                        )
                if (
                    !source.containsLiteral(
                        DNeuralUltrasoundDictationTextFacts(
                            name,
                            request.locale,
                            localization,
                        ),
                    )
                )
                    warnings.add(
                        textChanged,
                    )
            }
            patientGender -> {
                val gender =
                    (value as? DNeuralVoiceFieldValue.Gender)?.value
                        ?: return listOf(
                            genderUnverified,
                        )
                val spoken =
                    spokenGenders(
                        source.tokens,
                        localization,
                    )
                if (spoken.size != 1 || gender !in spoken)
                    warnings.add(
                        genderUnverified,
                    )
            }
            patientDateOfBirth -> {
                val date =
                    (value as? DNeuralVoiceFieldValue.Date)?.value
                        ?: return listOf(
                            dateUnverified,
                        )
                val spokenDates =
                    dates(
                        sourceQuote,
                        request.locale,
                        localization,
                    )
                if (date !in spokenDates)
                    warnings.add(
                        dateUnverified,
                    )
                if (spokenDates.size > 1)
                    warnings.add(
                        ambiguousDictation,
                    )
            }
            patientHeightCM,
            patientWeightKG -> {
                val number =
                    (value as? DNeuralVoiceFieldValue.Number)?.value
                        ?: return listOf(
                            numberMismatch,
                        )
                val conversions =
                    when (fieldId) {
                        patientHeightCM ->
                            mapOf(
                                DNeuralDictationUnit.centimeter to
                                    1.0,
                                DNeuralDictationUnit.meter to
                                    100.0,
                            )
                        patientWeightKG ->
                            mapOf(
                                DNeuralDictationUnit.kilogram to
                                    1.0,
                                DNeuralDictationUnit.gram to
                                    0.001,
                            )
                        else ->
                            error(
                                "Measurement field required",
                            )
                    }
                warnings.addAll(
                    measurementWarnings(
                        number,
                        DNeuralUltrasoundDictationTextFacts(
                            measurementEvidence(
                                sourceQuote,
                                fieldId,
                                localization,
                            ),
                            request.locale,
                            localization,
                        ),
                        request.locale,
                        conversions,
                        localization,
                    ),
                )
            }
            patientComplaints,
            examinationDescription -> {
                val text =
                    (value as? DNeuralVoiceFieldValue.Text)?.value
                        ?: return listOf(
                            textChanged,
                        )
                val proposed =
                    DNeuralUltrasoundDictationTextFacts(
                        text,
                        request.locale,
                        localization,
                    )
                if (source.sides != proposed.sides)
                    warnings.add(
                        sideMismatch,
                    )
                if (source.negationCount != proposed.negationCount)
                    warnings.add(
                        negationMismatch,
                    )
                if (source.numbers != proposed.numbers)
                    warnings.add(
                        numberMismatch,
                    )
                if (
                    source.units != proposed.units ||
                        (source.numbers == proposed.numbers &&
                            source.measurements != proposed.measurements)
                )
                    warnings.add(
                        unitMismatch,
                    )
                if (
                    !source.containsLiteral(
                        proposed,
                    )
                )
                    warnings.add(
                        textChanged,
                    )
            }
            isPatientPreparedForExamination -> {
                val isPrepared =
                    (value as? DNeuralVoiceFieldValue.Boolean)?.value
                        ?: return listOf(
                            negationMismatch,
                        )
                val spoken =
                    DNeuralUltrasoundPatientReadiness.parse(
                        sourceQuote,
                        localization,
                    )
                        ?: return listOf(
                            negationMismatch,
                        )
                if (spoken.first != isPrepared)
                    return listOf(
                        negationMismatch,
                    )
            }
        }
        val segment =
            sourceSegment(
                sourceQuote,
                request.text,
            )
        val context =
            DNeuralUltrasoundDictationTextFacts(
                segment,
                request.locale,
                localization,
            )
        if (
            context.isUncertaintyCuePresent ||
                hasNumericSelfCorrection(
                    segment,
                    request.locale,
                    localization,
                ) ||
                hasDiscourseCorrection(
                    segment,
                    localization,
                ) ||
                hasFollowingCorrection(
                    sourceQuote,
                    request.text,
                    localization,
                )
        )
            warnings.add(
                ambiguousDictation,
            )
        when (fieldId) {
            patientDateOfBirth ->
                if (
                    dates(
                            segment,
                            request.locale,
                            localization,
                        )
                        .size > 1
                )
                    warnings.add(
                        ambiguousDictation,
                    )
            patientGender -> {
                if (
                    isFetalGender(
                        sourceQuote,
                        segment,
                        localization,
                    )
                )
                    warnings.add(
                        genderUnverified,
                    )
                if (
                    spokenGenders(
                            context.tokens,
                            localization,
                        )
                        .size > 1
                )
                    warnings.add(
                        ambiguousDictation,
                    )
            }
            patientComplaints -> {
                if (context.sides.size > 1 && context.sides != source.sides)
                    warnings.add(
                        ambiguousDictation,
                    )
                if (
                    hasIncompleteComplaintQuote(
                        sourceQuote,
                        request.text,
                        localization,
                    )
                )
                    warnings.add(
                        ambiguousDictation,
                    )
                if (
                    Regex(
                            localization.pattern(
                                Key.clinicalTextInComplaint,
                            ),
                        )
                        .containsMatchIn(
                            sourceQuote,
                        )
                )
                    warnings.add(
                        ambiguousDictation,
                    )
            }
            examinationDescription -> {
                if (context.sides.size > 1 && context.sides != source.sides)
                    warnings.add(
                        ambiguousDictation,
                    )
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
                    warnings.add(
                        ambiguousDictation,
                    )
                if (
                    DNeuralUltrasoundDictationFollowingFieldCue
                        .isInsideDescription(
                            sourceQuote,
                            localization,
                        )
                )
                    warnings.add(
                        ambiguousDictation,
                    )
                if (
                    hasIncompleteObservationQuote(
                        sourceQuote,
                        request.text,
                        localization,
                    )
                )
                    warnings.add(
                        ambiguousDictation,
                    )
                if (
                    Regex(
                            localization.pattern(
                                Key.reportCue,
                            ),
                        )
                        .containsMatchIn(
                            sourceQuote,
                        ) &&
                        !Regex(
                                localization.pattern(
                                    Key.ultrasoundWord,
                                ),
                            )
                            .containsMatchIn(
                                sourceQuote,
                            )
                )
                    warnings.add(
                        ambiguousDictation,
                    )
            }
            examinationNumber,
            patientName,
            patientHeightCM,
            patientWeightKG,
            isPatientPreparedForExamination -> Unit
        }
        return warnings.distinct().sortedBy { it.name }
    }

    private fun measurementWarnings(
        number: Double,
        source: DNeuralUltrasoundDictationTextFacts,
        locale: Locale,
        conversions: Map<DNeuralDictationUnit, Double>,
        localization: DNeuralUltrasoundDictationLocalization,
    ): List<DNeuralVoiceProposalWarning> {
        val digitMeasurements =
            source.measurements.flatMap { (unit, values) ->
                conversions[unit]?.let { factor -> values.map { it * factor } } ?: emptyList()
            }
        val spokenMeasurements =
            source.tokens.indices.mapNotNull { index ->
                val unit =
                    DNeuralDictationUnit.fromWord(
                        source.tokens[index],
                        localization,
                    ) ?: return@mapNotNull null
                val factor = conversions[unit] ?: return@mapNotNull null
                if (index == 0) return@mapNotNull null
                (minOf(
                        4,
                        index,
                    ) downTo 1)
                    .firstNotNullOfOrNull { count ->
                        DNeuralSpokenCardinal.parse(
                            source.tokens
                                .subList(
                                    index - count,
                                    index,
                                )
                                .joinToString(
                                    " ",
                                ),
                            locale,
                            localization.numbers,
                        )
                    }
                    ?.let { it * factor }
            }
        val converted = digitMeasurements + spokenMeasurements
        val warnings = mutableListOf<DNeuralVoiceProposalWarning>()
        if (converted.isEmpty()) {
            if (number in source.numbers)
                warnings.add(
                    unitMismatch,
                )
            else {
                warnings.add(
                    numberMismatch,
                )
                if (source.units.isEmpty())
                    warnings.add(
                        unitMismatch,
                    )
            }
        } else if (
            converted.none {
                abs(
                    it - number,
                ) < 0.0001
            }
        )
            warnings.add(
                numberMismatch,
            )
        if (
            converted.firstOrNull()?.let { first ->
                converted.any {
                    abs(
                        it - first,
                    ) > 0.0001
                }
            } == true
        )
            warnings.add(
                ambiguousDictation,
            )
        if (
            !conversions.keys.containsAll(
                source.units,
            )
        )
            warnings.add(
                unitMismatch,
            )
        return warnings
    }

    private fun hasCitedIdentifier(
        identifier: String,
        quote: String,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Boolean {
        val literalPattern =
            """(?<![\p{L}\p{N}])""" +
                DNeuralUltrasoundDictationIdentifierCue
                    .pattern(
                        localization,
                    ) +
                localization.pattern(
                    Key.citedIdentifierPrefix,
                ) +
                Regex.escape(
                    identifier,
                ) +
                """(?![\p{L}\p{N}_/-])"""
        val match =
            Regex(
                    literalPattern,
                    RegexOption.IGNORE_CASE,
                )
                .find(
                    quote,
                )
        if (
            Regex(
                    """^[\p{L}\p{N}]+(?:[-_/][\p{L}\p{N}]+)*$""",
                )
                .containsMatchIn(
                    identifier,
                ) && match != null
        ) {
            val nextWord =
                DNeuralUltrasoundDictationTextFacts.matches(
                        """^\s*([\p{L}]+)""",
                        quote.substring(
                            match.range.last + 1,
                        ),
                    )
                    .firstOrNull()
                    ?.trim()
                    ?.lowercase(
                        locale,
                    )
            return nextWord?.let {
                DNeuralDictationUnit.fromWord(
                    it,
                    localization,
                )
            } == null
        }
        return hasSpokenIdentifier(
            identifier,
            quote,
            locale,
            localization,
        )
    }

    private fun hasSpokenIdentifier(
        identifier: String,
        quote: String,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Boolean {
        val match =
            Regex(
                    DNeuralUltrasoundDictationIdentifierCue
                        .pattern(
                            localization,
                        ),
                    RegexOption.IGNORE_CASE,
                )
                .find(
                    quote,
                ) ?: return false
        val spoken =
            Regex(
                    localization.pattern(
                        Key.spokenIdentifierPrefix,
                    ),
                    RegexOption.IGNORE_CASE,
                )
                .replace(
                    quote.substring(
                        match.range.last + 1,
                    ),
                    "",
                )
                .trim()
        if (
            Regex(
                    """^[0-9]+(?:\s*,\s*[0-9]+){1,2}$""",
                )
                .matches(
                    spoken,
                )
        ) {
            val digits =
                spoken.filter(
                    Char::isDigit,
                )
            return digits.length <= 4 && digits == identifier
        }
        return DNeuralSpokenDigitSequence.parse(
            spoken,
            locale,
            localization.numbers,
        ) == identifier
    }

    private fun spokenGenders(
        tokens: List<String>,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Set<DNeuralVoiceGender> = buildSet {
        for (token in tokens) {
            if (
                localization.matches(
                    Key.maleEvidence,
                    token,
                )
            )
                add(
                    DNeuralVoiceGender.male,
                )
            if (
                localization.matches(
                    Key.femaleEvidence,
                    token,
                )
            )
                add(
                    DNeuralVoiceGender.female,
                )
        }
    }

    private fun dates(
        text: String,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Set<LocalDate> {
        val pattern =
            """(?<!\d)(?:\d{4}[-./]\d{1,2}[-./]\d{1,2}|\d{1,2}[-./]\d{1,2}[-./]\d{4})(?!\d)"""
        val formats =
            listOf(
                "yyyy-MM-dd",
                "yyyy.MM.dd",
                "yyyy/MM/dd",
                "dd.MM.yyyy",
                "dd-MM-yyyy",
                "dd/MM/yyyy",
            )
        val result = mutableSetOf<LocalDate>()
        for (literal in
            DNeuralUltrasoundDictationTextFacts.matches(
                pattern,
                text,
            )) {
            for (format in formats) {
                val formatter =
                    SimpleDateFormat(
                            format,
                            Locale.US,
                        )
                        .apply {
                            isLenient = false
                            timeZone =
                                TimeZone.getTimeZone(
                                    "UTC",
                                )
                        }
                val position =
                    ParsePosition(
                        0,
                    )
                val date =
                    formatter.parse(
                        literal,
                        position,
                    )
                if (date != null && position.index == literal.length) {
                    result.add(
                        date
                            .toInstant()
                            .atZone(
                                ZoneOffset.UTC,
                            )
                            .toLocalDate(),
                    )
                    break
                }
            }
        }
        for (literal in
            DNeuralUltrasoundDictationTextFacts.matches(
                localization.pattern(
                    Key.verbalDate,
                ),
                text,
            )) {
            try {
                (DNeuralVoiceFieldValue.parse(
                        patientDateOfBirth,
                        literal,
                        locale,
                        localization,
                    ) as? DNeuralVoiceFieldValue.Date)
                    ?.let {
                        result.add(
                            it.value,
                        )
                    }
            } catch (
            _: DNeuralUltrasoundDictationProposalError,
            ) {}
        }
        DNeuralUltrasoundDictationSpokenBirthDate.parse(
                text,
                locale,
                localization,
            )
            ?.let {
                result.add(
                    it,
                )
            }
        return result
    }

    private fun sourceSegment(
        quote: String,
        text: String,
    ): String {
        val index =
            text.indexOf(
                quote,
            )
        if (index < 0) return quote
        val boundaries =
            Regex(
                    """[;\n]|[.!?](?=\s|$)""",
                )
                .findAll(
                    text,
                )
                .toList()
        val start =
            boundaries.lastOrNull { it.range.last + 1 <= index }?.let { it.range.last + 1 } ?: 0
        val end =
            boundaries
                .firstOrNull { it.range.last + 1 >= index + quote.length }
                ?.let { it.range.last + 1 } ?: text.length
        return text.substring(
            start,
            end,
        )
    }

    fun hasFetalGenderEvidence(
        quote: String,
        text: String,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Boolean =
        isFetalGender(
            quote,
            sourceSegment(
                quote,
                text,
            ),
            localization,
        )

    private fun isFetalGender(
        quote: String,
        segment: String,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Boolean {
        val index =
            segment.indexOf(
                quote,
            )
        if (index < 0) return false
        val prefix =
            segment.substring(
                0,
                index + quote.length,
            )
        val fetal =
            lastMatch(
                localization.pattern(
                    Key.fetalCue,
                ),
                prefix,
                prefix.length,
            )
        val patient =
            lastMatch(
                localization.pattern(
                    Key.motherCue,
                ),
                prefix,
                prefix.length,
            )
        if (fetal != null && (patient == null || fetal.first > patient.first)) return true
        return Regex(
                localization.pattern(
                    Key.followingFetalCue,
                ),
                RegexOption.IGNORE_CASE,
            )
            .containsMatchIn(
                segment.substring(
                    index + quote.length,
                ),
            )
    }

    private fun measurementEvidence(
        quote: String,
        fieldId: DNeuralUltrasoundVoiceFieldId,
        localization: DNeuralUltrasoundDictationLocalization,
    ): String {
        val cue =
            when (fieldId) {
                patientHeightCM ->
                    localization.pattern(
                        Key.heightEvidenceCue,
                    )
                patientWeightKG ->
                    localization.pattern(
                        Key.weightEvidenceCue,
                    )
                examinationNumber,
                patientName,
                patientGender,
                patientDateOfBirth,
                patientComplaints,
                examinationDescription,
                isPatientPreparedForExamination -> return quote
            }
        val start =
            Regex(
                    cue,
                    RegexOption.IGNORE_CASE,
                )
                .find(
                    quote,
                ) ?: return quote
        val suffix =
            Regex(
                    """^(?:[:：]\s*|[.,]\s+)""",
                )
                .replace(
                    quote
                        .substring(
                            start.range.last + 1,
                        )
                        .trim(),
                    "",
                )
        val end =
            Regex(
                    localization.pattern(
                        Key.followingMeasurementField,
                    ),
                    RegexOption.IGNORE_CASE,
                )
                .find(
                    suffix,
                )
                ?.range
                ?.first ?: suffix.length
        return start.value +
            " " +
            suffix.substring(
                0,
                end,
            )
    }

    private fun hasIncompleteComplaintQuote(
        quote: String,
        text: String,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Boolean {
        val index =
            text.indexOf(
                quote,
            )
        if (index < 0) return false
        val suffix =
            text.substring(
                index + quote.length,
            )
        val nextField =
            listOf(
                    DNeuralUltrasoundDictationObservationCue
                        .pattern(
                            localization,
                        ),
                    DNeuralUltrasoundDictationFollowingFieldCue
                        .recordPattern(
                            localization,
                        ),
                    DNeuralUltrasoundDictationFollowingFieldCue
                        .patientPattern(
                            localization,
                        ),
                    DNeuralUltrasoundDictationSectionCue
                        .measurement(
                            localization,
                        ),
                    localization.pattern(
                        Key.descriptionBoundary,
                    ),
                )
                .joinToString(
                    "|",
                )
        val end =
            Regex(
                    nextField,
                    RegexOption.IGNORE_CASE,
                )
                .find(
                    suffix,
                )
                ?.range
                ?.first ?: suffix.length
        return suffix
            .substring(
                0,
                end,
            )
            .any(
                Char::isLetter,
            )
    }

    private fun hasNumericSelfCorrection(
        text: String,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Boolean {
        if (
            Regex(
                    localization.pattern(
                        Key.numericSelfCorrection,
                    ),
                    RegexOption.IGNORE_CASE,
                )
                .containsMatchIn(
                    text,
                )
        )
            return true
        val tokens =
            DNeuralUltrasoundDictationTextFacts.matches(
                """[\p{L}\p{N}]+""",
                text.lowercase(
                    locale,
                ),
            )
        for (index in tokens.indices) {
            if (
                tokens[index] != localization.negativeCorrectionWord ||
                    index == 0 ||
                    index + 1 >= tokens.size
            )
                continue
            val preceding =
                (1..minOf(
                            4,
                            index,
                        ))
                    .any { count ->
                        DNeuralSpokenCardinal.parse(
                            tokens
                                .subList(
                                    index - count,
                                    index,
                                )
                                .joinToString(
                                    " ",
                                ),
                            locale,
                            localization.numbers,
                        ) != null
                    }
            val following =
                (1..minOf(
                            4,
                            tokens.size - index - 1,
                        ))
                    .any { count ->
                        DNeuralSpokenCardinal.parse(
                            tokens
                                .subList(
                                    index + 1,
                                    index + count + 1,
                                )
                                .joinToString(
                                    " ",
                                ),
                            locale,
                            localization.numbers,
                        ) != null
                    }
            if (preceding && following) return true
        }
        return false
    }

    private fun hasIncompleteObservationQuote(
        quote: String,
        text: String,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Boolean {
        val index =
            text.indexOf(
                quote,
            )
        if (index < 0) return false
        val end = index + quote.length
        val observation =
            lastMatch(
                DNeuralUltrasoundDictationObservationCue
                    .pattern(
                        localization,
                    ),
                text,
                end,
            )
        val complaint =
            lastMatch(
                DNeuralUltrasoundDictationSectionCue
                    .complaint(
                        localization,
                    ),
                text,
                end,
            )
        if (complaint != null && complaint.first > (observation?.first ?: 0)) return true
        if (observation == null) return false
        if (
            observation.last + 1 <= index &&
                text
                    .substring(
                        observation.last + 1,
                        index,
                    )
                    .any { it.isLetterOrDigit() }
        )
            return true
        val suffix =
            text.substring(
                end,
            )
        val nextFieldCue =
            "(?:" +
                listOf(
                        DNeuralUltrasoundDictationFollowingFieldCue
                            .recordPattern(
                                localization,
                            ),
                        localization.pattern(
                            Key.followingRecordBoundary,
                        ),
                        DNeuralUltrasoundDictationSectionCue
                            .complaint(
                                localization,
                            ),
                        DNeuralUltrasoundDictationSectionCue
                            .measurement(
                                localization,
                            ),
                        DNeuralUltrasoundDictationFollowingFieldCue
                            .patientPattern(
                                localization,
                            ),
                    )
                    .joinToString(
                        "|",
                    ) +
                ")"
        val next =
            Regex(
                    nextFieldCue,
                    RegexOption.IGNORE_CASE,
                )
                .find(
                    suffix,
                )
                ?.range
                ?.first ?: suffix.length
        return suffix
            .substring(
                0,
                next,
            )
            .any(
                Char::isLetter,
            )
    }

    private fun lastMatch(
        pattern: String,
        text: String,
        end: Int,
    ): IntRange? =
        Regex(
                pattern,
                RegexOption.IGNORE_CASE,
            )
            .findAll(
                text.substring(
                    0,
                    end,
                ),
            )
            .lastOrNull()
            ?.range

    private fun hasDiscourseCorrection(
        text: String,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Boolean =
        Regex(
                localization.pattern(
                    Key.discourseCorrection,
                ),
                RegexOption.IGNORE_CASE,
            )
            .containsMatchIn(
                text,
            )

    private fun hasFollowingCorrection(
        quote: String,
        text: String,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Boolean {
        val index =
            text.indexOf(
                quote,
            )
        if (index < 0) return false
        return Regex(
                localization.pattern(
                    Key.followingCorrection,
                ),
                RegexOption.IGNORE_CASE,
            )
            .containsMatchIn(
                text.substring(
                    index + quote.length,
                ),
            )
    }
}
