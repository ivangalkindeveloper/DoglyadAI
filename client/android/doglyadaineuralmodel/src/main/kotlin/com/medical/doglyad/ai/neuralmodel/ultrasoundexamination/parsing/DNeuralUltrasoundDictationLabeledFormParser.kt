package com.medical.doglyad.ai.neuralmodel

import com.medical.doglyad.ai.neuralmodel.DNeuralUltrasoundDictationLocalizationKey as Key
import com.medical.doglyad.ai.neuralmodel.DNeuralUltrasoundVoiceFieldId.*
import java.text.Normalizer
import java.util.Locale

object DNeuralUltrasoundDictationLabeledFormParser {
    private data class DNeuralUltrasoundLabeledValue
    constructor(
        val id: DNeuralUltrasoundVoiceFieldId,
        val quote: String,
        val rawValue: String,
        val isRecoveredWithoutLabel: Boolean = false,
    )

    private fun labels(
        localization: DNeuralUltrasoundDictationLocalization,
    ): List<Pair<DNeuralUltrasoundVoiceFieldId, String>> =
        listOf(
            examinationNumber to
                localization.pattern(
                    Key.examinationNumberLabel,
                ),
            patientName to
                localization.pattern(
                    Key.patientNameLabel,
                ),
            patientGender to
                localization.pattern(
                    Key.patientGenderLabel,
                ),
            patientDateOfBirth to
                localization.pattern(
                    Key.patientBirthDateLabel,
                ),
            patientHeightCM to
                localization.pattern(
                    Key.patientHeightLabel,
                ),
            patientWeightKG to
                localization.pattern(
                    Key.patientWeightLabel,
                ),
            patientComplaints to
                localization.pattern(
                    Key.patientComplaintsLabel,
                ),
            examinationDescription to
                localization.pattern(
                    Key.examinationDescriptionLabel,
                ),
            isPatientPreparedForExamination to
                "(?:${localization.pattern(Key.patientPreparedEvidence)}|${localization.pattern(Key.patientUnpreparedEvidence)})",
        )

    fun parse(
        request: DNeuralUltrasoundDictationParseRequest,
    ): DNeuralUltrasoundDictationProposal? {
        parseDelimited(
                request,
            )
            ?.let {
                return it
            }
        parseUndelimitedReordered(
                request,
            )
            ?.let {
                return it
            }
        val localization = request.localization
        val text = request.text
        val complaintsStart =
            firstLabelStart(
                patientComplaints,
                text,
                localization,
            )
        val descriptionStart =
            firstLabelStart(
                examinationDescription,
                text,
                localization,
            )
        val found =
            labels(
                    localization,
                )
                .mapNotNull { (id, label) ->
                    Regex(
                            """(?<![\p{L}\p{N}])$label(?![\p{L}\p{N}])""",
                            RegexOption.IGNORE_CASE,
                        )
                        .findAll(
                            text,
                        )
                        .firstOrNull {
                            isAllowedLabel(
                                id,
                                it,
                                text,
                                complaintsStart,
                                descriptionStart,
                                localization,
                            )
                        }
                        ?.let { id to it.range }
                }
        val first = found.firstOrNull() ?: return null
        if (
            !(found.size >= 2 ||
                (';' !in text &&
                    '\n' !in text &&
                    hasExplicitSeparator(
                        first.second,
                        text,
                    ))) ||
                text
                    .substring(
                        0,
                        first.second.first,
                    )
                    .trim(
                        ::isWhitespaceOrPunctuation,
                    )
                    .isNotEmpty()
        )
            return null
        if (
            found.zipWithNext().any { (previous, next) ->
                previous.second.last + 1 >= next.second.first
            }
        )
            return null
        return makeProposal(
            labeledValues(
                found,
                text,
            ),
            request,
        )
    }

    private fun hasExplicitSeparator(
        label: IntRange,
        source: String,
    ): Boolean =
        Regex(
                """^(?:[:：,，—–-]|\.(?=\s))""",
            )
            .containsMatchIn(
                source
                    .substring(
                        label.last + 1,
                    )
                    .trim(),
            )

    private fun parseUndelimitedReordered(
        request: DNeuralUltrasoundDictationParseRequest,
    ): DNeuralUltrasoundDictationProposal? {
        val localization = request.localization
        val text = request.text
        val complaintsStart =
            firstLabelStart(
                patientComplaints,
                text,
                localization,
            )
        val descriptionStart =
            firstLabelStart(
                examinationDescription,
                text,
                localization,
            )
        val found = mutableListOf<Pair<DNeuralUltrasoundVoiceFieldId, IntRange>>()
        for ((id, label) in
            labels(
                localization,
            )) {
            val matches =
                Regex(
                        """(?<![\p{L}\p{N}])$label(?![\p{L}\p{N}])""",
                        RegexOption.IGNORE_CASE,
                    )
                    .findAll(
                        text,
                    )
                    .filter {
                        isAllowedLabel(
                            id,
                            it,
                            text,
                            complaintsStart,
                            descriptionStart,
                            localization,
                        )
                    }
                    .toList()
            val first = matches.firstOrNull() ?: continue
            if (
                matches.size > 1 &&
                    !(id.isPatientComplaints &&
                        matches.size == 2 &&
                        text
                            .substring(
                                first.range.last + 1,
                                matches[1].range.first,
                            )
                            .trim(
                                ::isWhitespaceOrPunctuation,
                            )
                            .lowercase(
                                Locale.ROOT,
                            ) == localization.negativeCorrectionWord)
            )
                return null
            found.add(
                id to first.range,
            )
        }
        found.sortBy { it.second.first }
        val first = found.firstOrNull() ?: return null
        if (
            !(first.first.isExaminationDescription ||
                found.all {
                    hasExplicitSeparator(
                        it.second,
                        text,
                    )
                }) ||
                text
                    .substring(
                        0,
                        first.second.first,
                    )
                    .trim(
                        ::isWhitespaceOrPunctuation,
                    )
                    .isNotEmpty()
        )
            return null
        if (
            found.zipWithNext().any { (previous, next) ->
                previous.second.last + 1 >= next.second.first
            }
        )
            return null
        return makeProposal(
            labeledValues(
                found,
                text,
            ),
            request,
        )
    }

    private fun firstLabelStart(
        id: DNeuralUltrasoundVoiceFieldId,
        text: String,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Int? {
        val label =
            labels(
                    localization,
                )
                .firstOrNull { it.first == id }
                ?.second ?: return null
        return Regex(
                """(?<![\p{L}\p{N}])$label(?![\p{L}\p{N}])""",
                RegexOption.IGNORE_CASE,
            )
            .find(
                text,
            )
            ?.range
            ?.first
    }

    private fun isAllowedLabel(
        id: DNeuralUltrasoundVoiceFieldId,
        match: MatchResult,
        source: String,
        complaintsStart: Int?,
        descriptionStart: Int?,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Boolean {
        if (
            id.isPatientComplaints &&
                Regex(
                        localization.pattern(
                            Key.negativeLabelPrefix,
                        ),
                        RegexOption.IGNORE_CASE,
                    )
                    .containsMatchIn(
                        source.substring(
                            0,
                            match.range.first,
                        ),
                    )
        )
            return false
        val word =
            match.value.lowercase(
                Locale.ROOT,
            )
        if (id == patientName) {
            val tail =
                source.substring(
                    match.range.first,
                )
            for (key in
                listOf(
                    Key.patientPreparedEvidence,
                    Key.patientUnpreparedEvidence,
                )) {
                if (
                    Regex(
                            localization.pattern(
                                key,
                            ),
                            RegexOption.IGNORE_CASE,
                        )
                        .find(
                            tail,
                        )
                        ?.range
                        ?.first == 0
                )
                    return false
            }
        }
        val isAlias =
            when (id) {
                patientHeightCM ->
                    localization.matches(
                        Key.heightAlias,
                        word,
                    )
                patientWeightKG ->
                    localization.matches(
                        Key.weightAlias,
                        word,
                    )
                examinationNumber,
                patientName,
                patientGender,
                patientDateOfBirth,
                patientComplaints,
                examinationDescription,
                isPatientPreparedForExamination -> false
            }
        if (!isAlias) return true
        if (complaintsStart == null || descriptionStart == null) return false
        return if (descriptionStart < complaintsStart) match.range.first > complaintsStart
        else match.range.first < complaintsStart
    }

    private fun labeledValues(
        found:
            List<
                Pair<DNeuralUltrasoundVoiceFieldId, IntRange>
            >,
        source: String,
    ): List<DNeuralUltrasoundLabeledValue> =
        found.mapIndexed { index, label ->
            val end =
                found
                    .getOrNull(
                        index + 1,
                    )
                    ?.second
                    ?.first ?: source.length
            DNeuralUltrasoundLabeledValue(
                label.first,
                source
                    .substring(
                        label.second.first,
                        end,
                    )
                    .trim(),
                Regex(
                        """^[.—–-]\s+""",
                    )
                    .replace(
                        source
                            .substring(
                                label.second.last + 1,
                                end,
                            )
                            .trim {
                                it.isWhitespace() || it in ":;,，"
                            },
                        "",
                    ),
            )
        }

    private fun parseDelimited(
        request: DNeuralUltrasoundDictationParseRequest,
    ): DNeuralUltrasoundDictationProposal? {
        val parts =
            request.text
                .split(
                    ';',
                    '\n',
                )
                .map { it.trim() }
                .filter { it.isNotEmpty() }
        if (parts.size <= 1) return null
        val values =
            parts.mapNotNull { part ->
                labels(
                        request.localization,
                    )
                    .firstNotNullOfOrNull { (id, label) ->
                        Regex(
                                """^$label\s*[:：]\s*""",
                                RegexOption.IGNORE_CASE,
                            )
                            .find(
                                part,
                            )
                            ?.let {
                                DNeuralUltrasoundLabeledValue(
                                    id,
                                    part,
                                    part.substring(
                                        it.range.last + 1,
                                    ),
                                )
                            }
                    }
            }
        if (values.isEmpty() || values.size * 2 < parts.size) return null
        val counts = values.groupingBy { it.id }.eachCount()
        return makeProposal(
            values.filter { counts[it.id] == 1 },
            request,
        )
    }

    private fun makeProposal(
        values: List<DNeuralUltrasoundLabeledValue>,
        request: DNeuralUltrasoundDictationParseRequest,
    ): DNeuralUltrasoundDictationProposal {
        val localization = request.localization
        val proposals = mutableListOf<DNeuralUltrasoundVoiceFieldProposal>()
        for (entry in
            recoveringUnlabeledGender(
                recoveringMisheardComplaintLabel(
                    values,
                    localization,
                ),
                localization,
            )) {
            if (entry.id !in request.allowedFields) continue
            var rawValue =
                Regex(
                        """^[.?!–—]\s+""",
                    )
                    .replace(
                        entry.rawValue.trim {
                            it.isWhitespace() || it in ":;,"
                        },
                        "",
                    )
            if (entry.id.isPatientComplaints)
                rawValue =
                    Regex(
                            localization.pattern(
                                Key
                                    .trailingDescriptionFalseStart,
                            ),
                            RegexOption.IGNORE_CASE,
                        )
                        .replace(
                            rawValue,
                            "",
                        )
            var isMeasurementBoundaryRecovered = false
            when (entry.id) {
                patientHeightCM,
                patientWeightKG ->
                    leadingMeasurement(
                            rawValue,
                            entry.id,
                            localization,
                        )
                        ?.let {
                            rawValue = it
                            isMeasurementBoundaryRecovered = true
                        }
                examinationNumber,
                patientName,
                patientGender,
                patientDateOfBirth,
                patientComplaints,
                examinationDescription,
                isPatientPreparedForExamination -> Unit
            }
            val correctedNumber =
                when (entry.id) {
                    examinationDescription ->
                        DNeuralUltrasoundDictationNumericCorrection
                            .apply(
                                rawValue,
                                localization,
                            )
                    examinationNumber,
                    patientName,
                    patientGender,
                    patientDateOfBirth,
                    patientHeightCM,
                    patientWeightKG,
                    patientComplaints,
                    isPatientPreparedForExamination -> rawValue
                }
            val isNumericSelfCorrectionPresent = correctedNumber != rawValue
            rawValue =
                when (entry.id) {
                    examinationDescription ->
                        DNeuralUltrasoundDictationDescriptionNormalizer
                            .normalize(
                                correctedNumber,
                                request.locale,
                                localization,
                            )
                    examinationNumber,
                    patientName,
                    patientGender,
                    patientDateOfBirth,
                    patientHeightCM,
                    patientWeightKG,
                    patientComplaints,
                    isPatientPreparedForExamination -> correctedNumber
                }
            if (
                isUnfinishedDescription(
                    rawValue,
                    entry.id,
                    localization,
                ) ||
                    isUnresolvedDescription(
                        rawValue,
                        entry.id,
                        request.locale,
                        localization,
                    )
            )
                continue
            val value =
                parseValue(
                    rawValue,
                    entry.id,
                    request.locale,
                    localization,
                ) ?: continue
            val warnings =
                DNeuralUltrasoundDictationProposalValidator
                    .warnings(
                        entry.id,
                        value,
                        entry.quote,
                        request,
                    )
                    .toMutableList()
            if (
                entry.id == patientGender &&
                    DNeuralUltrasoundDictationProposalValidator
                        .hasFetalGenderEvidence(
                            entry.quote,
                            request.text,
                            localization,
                        )
            )
                continue
            if (
                (isNumericSelfCorrectionPresent ||
                    isMeasurementAliasQuote(
                        entry,
                        localization,
                    ) ||
                    entry.isRecoveredWithoutLabel ||
                    isMeasurementBoundaryRecovered ||
                    (entry.id.isExaminationNumber &&
                        Regex(
                                "[.,–—-]",
                            )
                            .containsMatchIn(
                                rawValue,
                            ))) && DNeuralVoiceProposalWarning.ambiguousDictation !in warnings
            )
                warnings.add(
                    DNeuralVoiceProposalWarning
                        .ambiguousDictation,
                )
            proposals.add(
                DNeuralUltrasoundVoiceFieldProposal(
                    entry.id,
                    value,
                    entry.quote,
                    warnings = warnings,
                ),
            )
        }
        return DNeuralUltrasoundDictationProposal(
            DNeuralDictationProposalSource.labeledDictation,
            proposals,
        )
    }

    private fun recoveringMisheardComplaintLabel(
        values: List<DNeuralUltrasoundLabeledValue>,
        localization: DNeuralUltrasoundDictationLocalization,
    ): List<DNeuralUltrasoundLabeledValue> {
        if (values.any { it.id == patientComplaints }) return values
        val result = mutableListOf<DNeuralUltrasoundLabeledValue>()
        for ((index, entry) in values.withIndex()) {
            result.add(
                entry,
            )
            if (
                entry.id != patientWeightKG ||
                    values
                        .getOrNull(
                            index + 1,
                        )
                        ?.id != examinationDescription
            )
                continue
            val unitPattern =
                measurementUnitPattern(
                    patientWeightKG,
                    localization,
                ) ?: continue
            val pattern =
                """^[0-9]+(?:[.,][0-9]+)?\s*(?:$unitPattern)\s+(${localization.pattern(Key.complaintAlias)})\s+([\p{L}][^0-9]*)$"""
            val groups =
                captures(
                    pattern,
                    entry.rawValue,
                ) ?: continue
            if (groups.size != 2) continue
            val complaint =
                groups[1].trim(
                    ::isWhitespaceOrPunctuation,
                )
            val cueIndex =
                entry.rawValue.indexOf(
                    groups[0],
                )
            if (complaint.isEmpty() || cueIndex < 0) continue
            result.add(
                DNeuralUltrasoundLabeledValue(
                    patientComplaints,
                    entry.rawValue.substring(
                        cueIndex,
                    ),
                    complaint,
                    true,
                ),
            )
        }
        return result
    }

    private fun recoveringUnlabeledGender(
        values: List<DNeuralUltrasoundLabeledValue>,
        localization: DNeuralUltrasoundDictationLocalization,
    ): List<DNeuralUltrasoundLabeledValue> {
        if (
            values.any {
                isGenderField(
                    it.id,
                )
            }
        )
            return values
        val result = mutableListOf<DNeuralUltrasoundLabeledValue>()
        for ((index, entry) in values.withIndex()) {
            if (
                !isPatientDatePair(
                    entry.id,
                    values
                        .getOrNull(
                            index + 1,
                        )
                        ?.id,
                )
            ) {
                result.add(
                    entry,
                )
                continue
            }
            val match =
                Regex(
                        localization.pattern(
                            Key.unlabeledGender,
                        ),
                        RegexOption.IGNORE_CASE,
                    )
                    .find(
                        entry.rawValue,
                    )
            if (match == null || match.range.first <= 0) {
                result.add(
                    entry,
                )
                continue
            }
            val rawIndex =
                entry.quote.lastIndexOf(
                    entry.rawValue,
                )
            if (rawIndex < 0) {
                result.add(
                    entry,
                )
                continue
            }
            val prefixLength = rawIndex + match.range.first
            if (prefixLength <= 0) {
                result.add(
                    entry,
                )
                continue
            }
            result.add(
                DNeuralUltrasoundLabeledValue(
                    entry.id,
                    entry.quote.substring(
                        0,
                        prefixLength,
                    ),
                    entry.rawValue.substring(
                        0,
                        match.range.first,
                    ),
                ),
            )
            result.add(
                DNeuralUltrasoundLabeledValue(
                    patientGender,
                    match.value.trim(),
                    match.groupValues[1],
                    true,
                ),
            )
        }
        return result
    }

    private fun isGenderField(
        id: DNeuralUltrasoundVoiceFieldId,
    ): Boolean = id == patientGender

    private fun isPatientDatePair(
        current: DNeuralUltrasoundVoiceFieldId,
        next: DNeuralUltrasoundVoiceFieldId?,
    ): Boolean =
        (current == patientName && next == patientDateOfBirth) ||
            (current == patientDateOfBirth && next == patientName)

    private fun isMeasurementAliasQuote(
        entry: DNeuralUltrasoundLabeledValue,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Boolean =
        when (entry.id) {
            patientHeightCM ->
                Regex(
                        localization.pattern(
                            Key.heightAliasPrefix,
                        ),
                    )
                    .containsMatchIn(
                        entry.quote.lowercase(
                            Locale.ROOT,
                        ),
                    )
            patientWeightKG ->
                Regex(
                        localization.pattern(
                            Key.weightAliasPrefix,
                        ),
                    )
                    .containsMatchIn(
                        entry.quote.lowercase(
                            Locale.ROOT,
                        ),
                    )
            examinationNumber,
            patientName,
            patientGender,
            patientDateOfBirth,
            patientComplaints,
            examinationDescription,
            isPatientPreparedForExamination -> false
        }

    private fun isUnfinishedDescription(
        raw: String,
        id: DNeuralUltrasoundVoiceFieldId,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Boolean {
        if (!id.isExaminationDescription) return false
        val trimmed = raw.trim()
        return trimmed.endsWith(
            "...",
        ) ||
            trimmed.endsWith(
                "…",
            ) ||
            localization.matches(
                Key.unfinishedDescription,
                trimmed
                    .trim(
                        ::isPunctuation,
                    )
                    .lowercase(
                        Locale.ROOT,
                    ),
            )
    }

    private fun isUnresolvedDescription(
        raw: String,
        id: DNeuralUltrasoundVoiceFieldId,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ): Boolean {
        if (!id.isExaminationDescription) return false
        if (
            DNeuralUltrasoundDictationTextFacts(
                    raw,
                    locale,
                    localization,
                )
                .isUncertaintyCuePresent
        )
            return true
        val normalized =
            Normalizer.normalize(
                    raw.lowercase(
                        locale,
                    ),
                    Normalizer.Form.NFD,
                )
                .replace(
                    Regex(
                        """\p{M}+""",
                    ),
                    "",
                )
        return Regex(
                localization.pattern(
                    Key.sideCorrection,
                ),
            )
            .containsMatchIn(
                normalized,
            )
    }

    private fun parseValue(
        raw: String,
        id: DNeuralUltrasoundVoiceFieldId,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ): DNeuralVoiceFieldValue? =
        when (id) {
            examinationNumber -> {
                val number =
                    raw.trim(
                        ::isPunctuation,
                    )
                when {
                    captures(
                        "^[0-9]{1,8}$",
                        number,
                    ) != null ->
                        DNeuralVoiceFieldValue.Text(
                            number,
                        )
                    captures(
                        "^[0-9]+(?:[.,–—-][0-9]+)+$",
                        number,
                    ) != null &&
                        number.count(
                            Char::isDigit,
                        ) in 1..8 ->
                        DNeuralVoiceFieldValue.Text(
                            number.filter(
                                Char::isDigit,
                            ),
                        )
                    else ->
                        DNeuralSpokenDigitSequence.parse(
                                number,
                                locale,
                                localization.numbers,
                            )
                            ?.let {
                                DNeuralVoiceFieldValue.Text(
                                    it,
                                )
                            }
                            ?: captures(
                                    localization.pattern(
                                        Key.leadingSpokenZero,
                                    ),
                                    number,
                                )
                                ?.singleOrNull()
                                ?.let {
                                    DNeuralVoiceFieldValue
                                        .Text(
                                            "0$it",
                                        )
                                }
                }
            }
            patientName -> {
                val name =
                    raw.trim(
                        ::isPunctuation,
                    )
                if (
                    captures(
                        """^[\p{L}][\p{L}'’\-]*(?:\s+[\p{L}][\p{L}'’\-]*){0,3}$""",
                        name,
                    ) == null ||
                        DNeuralVoiceGender
                            .isIsolatedSpokenWord(
                                name,
                                localization,
                            )
                )
                    null
                else
                    DNeuralVoiceFieldValue.Text(
                        name,
                    )
            }
            patientGender ->
                DNeuralVoiceGender.fromSpokenWord(
                        raw.trim(
                            ::isPunctuation,
                        ),
                        localization,
                    )
                    ?.let {
                        DNeuralVoiceFieldValue.Gender(
                            it,
                        )
                    }
            patientDateOfBirth ->
                parseBirthDate(
                    raw,
                    locale,
                    localization,
                )
            patientHeightCM,
            patientWeightKG ->
                parseMeasurement(
                    raw,
                    id,
                    locale,
                    localization,
                )
            patientComplaints,
            examinationDescription ->
                raw.takeIf { it.isNotEmpty() }
                    ?.let {
                        DNeuralVoiceFieldValue.Text(
                            it,
                        )
                    }
            isPatientPreparedForExamination -> null
        }

    private fun parseBirthDate(
        raw: String,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ): DNeuralVoiceFieldValue? {
        val dateText =
            raw.trim(
                ::isPunctuation,
            )
        try {
            return DNeuralVoiceFieldValue.parse(
                patientDateOfBirth,
                dateText,
                locale,
                localization,
            )
        } catch (
        _: DNeuralUltrasoundDictationProposalError,
        ) {}
        val parts =
            captures(
                """^([0-9]{1,2})\.([0-9]{1,2})\.([0-9]{4})$""",
                dateText,
            )
        if (localization.isDayFirstNumericDates && parts?.size == 3) {
            val iso =
                "%04d-%02d-%02d"
                    .format(
                        Locale.ROOT,
                        parts[2].toInt(),
                        parts[1].toInt(),
                        parts[0].toInt(),
                    )
            return try {
                DNeuralVoiceFieldValue.parse(
                    patientDateOfBirth,
                    iso,
                    locale,
                    localization,
                )
            } catch (
            _: DNeuralUltrasoundDictationProposalError,
            ) {
                null
            }
        }
        val digits =
            if (
                captures(
                    """^[0-9\s:,./-]+$""",
                    dateText,
                ) != null
            )
                dateText.filter(
                    Char::isDigit,
                )
            else
                DNeuralSpokenDigitSequence.parse(
                    dateText,
                    locale,
                    localization.numbers,
                ) ?: return null
        if (digits.length != 8) return null
        return try {
            DNeuralVoiceFieldValue.parse(
                patientDateOfBirth,
                "${digits.take(4)}-${digits.drop(4).take(2)}-${digits.takeLast(2)}",
                locale,
                localization,
            )
        } catch (
        _: DNeuralUltrasoundDictationProposalError,
        ) {
            null
        }
    }

    private fun parseMeasurement(
        raw: String,
        id: DNeuralUltrasoundVoiceFieldId,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ): DNeuralVoiceFieldValue? {
        val text =
            Regex(
                    """[\s.!?;,]+$""",
                )
                .replace(
                    raw.trim(),
                    "",
                )
        val units =
            measurementUnitPattern(
                id,
                localization,
            ) ?: return null
        val groups =
            captures(
                """^([0-9]+(?:[.,][0-9]+)?)\s*($units)$""",
                text,
            )
                ?: captures(
                    """^([\p{L}]+(?:[\s-]+[\p{L}]+){0,3})\s+($units)$""",
                    text,
                )
                ?: return null
        if (groups.size != 2) return null
        val amount =
            groups[0]
                .replace(
                    ',',
                    '.',
                )
                .toDoubleOrNull()
                ?: DNeuralSpokenCardinal.parse(
                        groups[0],
                        locale,
                        localization.numbers,
                    )
                    ?.toDouble()
                ?: return null
        if (!amount.isFinite() || amount <= 0) return null
        val unit =
            groups[1].lowercase(
                Locale.ROOT,
            )
        val factor =
            when (id) {
                patientHeightCM ->
                    if (
                        localization.matches(
                            Key.meterValue,
                            unit,
                        )
                    )
                        100.0
                    else 1.0
                patientWeightKG ->
                    if (
                        localization.matches(
                            Key.gramValue,
                            unit,
                        )
                    )
                        0.001
                    else 1.0
                examinationNumber,
                patientName,
                patientGender,
                patientDateOfBirth,
                patientComplaints,
                examinationDescription,
                isPatientPreparedForExamination -> return null
            }
        return DNeuralVoiceFieldValue.Number(
            amount * factor,
        )
    }

    private fun measurementUnitPattern(
        id: DNeuralUltrasoundVoiceFieldId,
        localization: DNeuralUltrasoundDictationLocalization,
    ): String? =
        when (id) {
            patientHeightCM ->
                localization.pattern(
                    Key.heightUnits,
                )
            patientWeightKG ->
                localization.pattern(
                    Key.weightUnits,
                )
            examinationNumber,
            patientName,
            patientGender,
            patientDateOfBirth,
            patientComplaints,
            examinationDescription,
            isPatientPreparedForExamination -> null
        }

    private fun leadingMeasurement(
        raw: String,
        id: DNeuralUltrasoundVoiceFieldId,
        localization: DNeuralUltrasoundDictationLocalization,
    ): String? {
        val units =
            measurementUnitPattern(
                id,
                localization,
            ) ?: return null
        val match =
            Regex(
                    """^([0-9]+(?:[.,][0-9]+)?\s*(?:$units))(?=\s+[\p{L}])""",
                    RegexOption.IGNORE_CASE,
                )
                .find(
                    raw,
                ) ?: return null
        val prefix = match.groups[1] ?: return null
        if (
            raw.substring(
                    prefix.range.last + 1,
                )
                .any(
                    Char::isDigit,
                )
        )
            return null
        return prefix.value
    }

    private fun captures(
        pattern: String,
        text: String,
    ): List<String>? =
        Regex(
                pattern,
                RegexOption.IGNORE_CASE,
            )
            .matchEntire(
                text,
            )
            ?.groupValues
            ?.drop(
                1,
            )

    private fun isPunctuation(
        char: Char,
    ): Boolean =
        Regex(
                """\p{P}""",
            )
            .matches(
                char.toString(),
            )

    private fun isWhitespaceOrPunctuation(
        char: Char,
    ): Boolean =
        char.isWhitespace() ||
            isPunctuation(
                char,
            )
}
