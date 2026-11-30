package com.medical.doglyad.ai.utility.extension

import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

fun Instant.localized(
    locale: Locale,
): String =
    DateTimeFormatter.ofLocalizedDate(
            FormatStyle.SHORT,
        )
        .withLocale(
            locale,
        )
        .withZone(
            ZoneId.systemDefault(),
        )
        .format(
            this,
        )

fun Instant.localizedTime(): String =
    DateTimeFormatter.ofPattern(
            "HH:mm",
            Locale.ROOT,
        )
        .withZone(
            ZoneId.systemDefault(),
        )
        .format(
            this,
        )

fun Instant.localizedDateTime(
    locale: Locale,
): String = "${localized(locale)} ${localizedTime()}"

fun java.time.LocalDate.localizedDayTitle(
    todayTitle: String,
    yesterdayTitle: String,
    relativeTo: Instant = Instant.now(),
    calendar: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault(),
): String {
    val today =
        relativeTo
            .atZone(
                calendar,
            )
            .toLocalDate()
    if (this == today) return todayTitle
    if (
        this ==
            today.minusDays(
                1,
            )
    )
        return yesterdayTitle
    val pattern =
        when {
            year == today.year ->
                android.text.format.DateFormat
                    .getBestDateTimePattern(
                        locale,
                        "dMMMM",
                    )
            locale.language == "ru" -> "d MMMM yyyy"
            else ->
                android.text.format.DateFormat
                    .getBestDateTimePattern(
                        locale,
                        "dMMMMyyyy",
                    )
        }
    return format(
        DateTimeFormatter.ofPattern(
            pattern,
            locale,
        ),
    )
}
