package com.medical.doglyad.ai.neuralmodel

import java.text.ParsePosition
import java.text.SimpleDateFormat
import java.time.DateTimeException
import java.time.LocalDate
import java.time.ZoneOffset
import java.time.format.DateTimeParseException
import java.util.Locale
import java.util.TimeZone

fun DNeuralVoiceFieldValue.Companion.parse(
    fieldId: DNeuralUltrasoundVoiceFieldId,
    text: String,
    locale: Locale,
    localization: DNeuralUltrasoundDictationLocalization,
): DNeuralVoiceFieldValue {
    val trimmed = text.trim()
    if (trimmed.isEmpty())
        throw DNeuralUltrasoundDictationProposalError
            .invalidValue(
                fieldId,
            )
    return when (fieldId) {
        DNeuralUltrasoundVoiceFieldId.examinationNumber,
        DNeuralUltrasoundVoiceFieldId.patientName,
        DNeuralUltrasoundVoiceFieldId.patientComplaints,
        DNeuralUltrasoundVoiceFieldId.examinationDescription ->
            DNeuralVoiceFieldValue.Text(
                text,
            )
        DNeuralUltrasoundVoiceFieldId.patientGender ->
            DNeuralVoiceFieldValue.Gender(
                DNeuralVoiceGender.entries.firstOrNull { it.name == trimmed }
                    ?: throw DNeuralUltrasoundDictationProposalError
                        .invalidValue(
                            fieldId,
                        ),
            )
        DNeuralUltrasoundVoiceFieldId.patientDateOfBirth ->
            DNeuralVoiceFieldValue.Date(
                parseCompleteDate(
                    trimmed,
                    locale,
                    localization,
                )
                    ?: throw DNeuralUltrasoundDictationProposalError
                        .invalidValue(
                            fieldId,
                        ),
            )
        DNeuralUltrasoundVoiceFieldId.patientHeightCM,
        DNeuralUltrasoundVoiceFieldId.patientWeightKG ->
            DNeuralVoiceFieldValue.Number(
                trimmed.toDoubleOrNull()?.takeIf { it.isFinite() && it > 0 }
                    ?: throw DNeuralUltrasoundDictationProposalError
                        .invalidValue(
                            fieldId,
                        ),
            )
        DNeuralUltrasoundVoiceFieldId.isPatientPreparedForExamination ->
            DNeuralVoiceFieldValue.Boolean(
                trimmed.toBooleanStrictOrNull()
                    ?: throw DNeuralUltrasoundDictationProposalError
                        .invalidValue(
                            fieldId,
                        ),
            )
    }
}

fun DNeuralVoiceFieldValue.Companion.normalizedPatientName(
    name: String,
    locale: Locale,
): String =
    Regex(
            "[\\p{L}]+",
        )
        .replace(
            name,
        ) {
            val word = it.value
            if (
                word ==
                    word.lowercase(
                        locale,
                    ) ||
                    word ==
                        word.uppercase(
                            locale,
                        )
            )
                word
                    .lowercase(
                        locale,
                    )
                    .replaceFirstChar {
                        it.titlecase(
                            locale,
                        )
                    }
            else word
        }

private fun parseCompleteDate(
    text: String,
    locale: Locale,
    localization: DNeuralUltrasoundDictationLocalization,
): LocalDate? {
    try {
        val date =
            LocalDate.parse(
                text,
            )
        if (date.toString() == text) return date
    } catch (
    _: DateTimeParseException,
    ) {}
    val match =
        Regex(
                localization.pattern(
                    DNeuralUltrasoundDictationLocalizationKey
                        .groupedNumericBirthDate,
                ),
                RegexOption.IGNORE_CASE,
            )
            .matchEntire(
                text,
            )
    if (match != null) {
        val parts =
            listOf(
                    "year",
                    "month",
                    "day",
                )
                .mapNotNull {
                    match.groups[it]
                        ?.value
                        ?.filter(
                            Char::isDigit,
                        )
                        ?.toIntOrNull()
                }
        if (parts.size == 3) {
            try {
                return LocalDate.of(
                    parts[0],
                    parts[1],
                    parts[2],
                )
            } catch (
            _: DateTimeException,
            ) {}
        }
        return null
    }
    for (format in localization.dateFormats) {
        val formatter =
            SimpleDateFormat(
                    format,
                    locale,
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
                text,
                position,
            ) ?: continue
        if (
            position.index == text.length &&
                formatter
                    .format(
                        date,
                    )
                    .equals(
                        text,
                        ignoreCase = true,
                    )
        )
            return date
                .toInstant()
                .atZone(
                    ZoneOffset.UTC,
                )
                .toLocalDate()
    }
    return null
}
