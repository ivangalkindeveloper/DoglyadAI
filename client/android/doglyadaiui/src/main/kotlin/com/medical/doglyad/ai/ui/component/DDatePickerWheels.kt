package com.medical.doglyad.ai.ui

import android.content.Context
import android.text.format.DateFormat
import android.view.Gravity
import android.widget.LinearLayout
import android.widget.NumberPicker
import java.text.DateFormatSymbols
import java.time.LocalDate
import java.util.Locale

class DDatePickerWheels
constructor(
    context: Context,
    private val locale: Locale,
) :
    LinearLayout(
        context,
    ) {
    private val dayPicker =
        NumberPicker(
            context,
        )
    private val monthPicker =
        NumberPicker(
            context,
        )
    private val yearPicker =
        NumberPicker(
            context,
        )
    private var range =
        LocalDate.now()
            .minusYears(
                100,
            )..LocalDate.now()
    private var selection = range.endInclusive
    private var onSelectionChanged: (LocalDate) -> Unit = {}
    private val months =
        DateFormatSymbols(
                locale,
            )
            .shortMonths

    init {
        orientation = HORIZONTAL
        gravity = Gravity.CENTER
        val order =
            DateFormat.getDateFormatOrder(
                context,
            )
        val margin = (8 * resources.displayMetrics.density).toInt()
        order.forEach { field ->
            val picker =
                when (field) {
                    'd' -> dayPicker
                    'M' -> monthPicker
                    'y' -> yearPicker
                    else ->
                        error(
                            "Unsupported native date field",
                        )
                }
            addView(
                picker,
                LayoutParams(
                        LayoutParams.WRAP_CONTENT,
                        LayoutParams.WRAP_CONTENT,
                    )
                    .apply {
                        marginStart = margin
                        marginEnd = margin
                    },
            )
        }
        dayPicker.setOnValueChangedListener { _, previous, value ->
            val date =
                when {
                    previous == dayPicker.maxValue && value == dayPicker.minValue ->
                        selection.plusDays(
                            1,
                        )
                    previous == dayPicker.minValue && value == dayPicker.maxValue ->
                        selection.minusDays(
                            1,
                        )
                    else ->
                        selection.withDayOfMonth(
                            value,
                        )
                }
            select(
                date,
            )
        }
        monthPicker.setOnValueChangedListener { _, previous, value ->
            val date =
                when {
                    previous == 12 && value == 1 ->
                        selection.plusMonths(
                            1,
                        )
                    previous == 1 && value == 12 ->
                        selection.minusMonths(
                            1,
                        )
                    else ->
                        selection.withMonth(
                            value,
                        )
                }
            select(
                date,
            )
        }
        yearPicker.setOnValueChangedListener { _, _, value ->
            select(
                selection.withYear(
                    value,
                ),
            )
        }
    }

    fun update(
        range: ClosedRange<LocalDate>,
        selection: LocalDate,
        isDisabled: Boolean,
        onSelectionChanged: (LocalDate) -> Unit,
    ) {
        this.range = range
        this.selection =
            selection.coerceIn(
                range,
            )
        this.onSelectionChanged = onSelectionChanged
        listOf(
                dayPicker,
                monthPicker,
                yearPicker,
            )
            .forEach { it.isEnabled = !isDisabled }
        updateSpinners()
    }

    private fun select(
        date: LocalDate,
    ) {
        selection =
            date.coerceIn(
                range,
            )
        updateSpinners()
        onSelectionChanged(
            selection,
        )
    }

    private fun updateSpinners() {
        yearPicker.minValue = range.start.year
        yearPicker.maxValue = range.endInclusive.year
        yearPicker.wrapSelectorWheel = false
        yearPicker.value = selection.year
        monthPicker.displayedValues = null
        monthPicker.minValue = if (selection.year == range.start.year) range.start.monthValue else 1
        monthPicker.maxValue =
            if (selection.year == range.endInclusive.year) range.endInclusive.monthValue else 12
        monthPicker.displayedValues =
            months.sliceArray(
                (monthPicker.minValue - 1) until
                    monthPicker.maxValue,
            )
        monthPicker.wrapSelectorWheel =
            selection.year > range.start.year && selection.year < range.endInclusive.year
        monthPicker.value = selection.monthValue
        dayPicker.minValue =
            if (selection.year == range.start.year && selection.month == range.start.month)
                range.start.dayOfMonth
            else 1
        dayPicker.maxValue =
            if (
                selection.year == range.endInclusive.year &&
                    selection.month == range.endInclusive.month
            )
                range.endInclusive.dayOfMonth
            else selection.lengthOfMonth()
        dayPicker.wrapSelectorWheel = selection > range.start && selection < range.endInclusive
        dayPicker.value = selection.dayOfMonth
    }
}
