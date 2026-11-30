package com.medical.doglyad.ai.tests

import android.widget.EditText
import android.widget.NumberPicker
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.matcher.ViewMatchers.isAssignableFrom
import androidx.test.platform.app.InstrumentationRegistry
import com.medical.doglyad.ai.application.router.SheetType
import com.medical.doglyad.ai.module.selectdateofbirth.*
import com.medical.doglyad.ai.ui.DDatePickerWheels
import com.medical.doglyad.ai.ui.DThemeWrapperModifier
import io.ivangalkindeveloper.router.RouteSheet
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Rule
import org.junit.Test

class SelectDateOfBirthInstrumentedTest constructor() {
    @get:Rule val compose = createComposeRule()

    @Test
    fun nativeWheelsUseTheSameCalendarRangeAndPreserveLeapDayBeforeDismissal() {
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
            )
        val today =
            LocalDate.of(
                2026,
                11,
                17,
            )
        val birthDate =
            LocalDate.of(
                2000,
                2,
                29,
            )
        var selected: LocalDate? = null
        var isDismissedBeforeCallback = false
        val model =
            SelectDateOfBirthViewModel(
                arguments =
                    SelectDateOfBirthArguments(
                        birthDate,
                    ) {
                        selected = it
                        isDismissedBeforeCallback = fixture.router.state.value.sheetEntry == null
                    },
                today = today,
                container = fixture.container,
                router = fixture.router,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
            )
        compose.setContent {
            DThemeWrapperModifier {
                SelectDateOfBirthBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            fixture.router.push(
                RouteSheet(
                    SheetType.selectDateOfBirth,
                ),
            )
        }
        onView(
                isAssignableFrom(
                    DDatePickerWheels::class.java,
                ),
            )
            .check { view, exception ->
                if (exception != null) throw exception
                val wheels = view as DDatePickerWheels
                assertEquals(
                    "ru",
                    wheels.resources.configuration.locales[0]
                        .language,
                )
                val day =
                    wheels.getChildAt(
                        0,
                    ) as NumberPicker
                val month =
                    wheels.getChildAt(
                        1,
                    ) as NumberPicker
                val year =
                    wheels.getChildAt(
                        2,
                    ) as NumberPicker
                assertEquals(
                    29,
                    day.value,
                )
                assertEquals(
                    29,
                    day.maxValue,
                )
                assertEquals(
                    2,
                    month.value,
                )
                assertEquals(
                    "февр.",
                    month.displayedValues[
                            month.value - month.minValue],
                )
                assertEquals(
                    2000,
                    year.value,
                )
                assertEquals(
                    today
                        .minusYears(
                            100,
                        )
                        .year,
                    year.minValue,
                )
                assertEquals(
                    today.year,
                    year.maxValue,
                )
                val input =
                    (0 until year.childCount)
                        .map {
                            year.getChildAt(
                                it,
                            )
                        }
                        .filterIsInstance<EditText>()
                        .single()
                input.requestFocus()
                input.setText(
                    "2004",
                )
                input.clearFocus()
            }
        compose.waitUntil(
            5000,
        ) {
            model.state.value.date ==
                LocalDate.of(
                    2004,
                    2,
                    29,
                )
        }
        compose
            .onNodeWithTag(
                "selectDateOfBirth.select",
            )
            .assertIsDisplayed()
            .performClick()
        assertEquals(
            LocalDate.of(
                2004,
                2,
                29,
            ),
            selected,
        )
        assertTrue(
            isDismissedBeforeCallback,
        )
    }

    @Test
    fun missingDateDefaultsToTodayAndClosingDoesNotApplyAnEditedDate() {
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
            )
        val today =
            LocalDate.of(
                2026,
                11,
                17,
            )
        var callbacks = 0
        val model =
            SelectDateOfBirthViewModel(
                arguments =
                    SelectDateOfBirthArguments() {
                        callbacks++
                    },
                today = today,
                container = fixture.container,
                router = fixture.router,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
            )
        compose.setContent {
            DThemeWrapperModifier {
                SelectDateOfBirthBottomSheetView(
                    model,
                )
            }
        }
        compose.runOnIdle {
            assertEquals(
                today,
                model.state.value.date,
            )
            model.onDateChanged(
                today.minusYears(
                    20,
                ),
            )
            model.onTapBack()
            assertEquals(
                0,
                callbacks,
            )
        }
    }

    @Test
    fun wheelsClampLeapDayAndLimitMonthsAndDaysAtBothEndsOfTheAllowedRange() {
        val fixture =
            AndroidTestModuleFactory(
                InstrumentationRegistry.getInstrumentation()
                    .context,
            )
        val today =
            LocalDate.of(
                2026,
                11,
                17,
            )
        val model =
            SelectDateOfBirthViewModel(
                arguments =
                    SelectDateOfBirthArguments(
                        LocalDate.of(
                            2000,
                            2,
                            29,
                        ),
                    ) {},
                today = today,
                container = fixture.container,
                router = fixture.router,
                getSettingsAI = fixture.getSettingsAI,
                getSubscriptionStatus =
                    fixture.getSubscriptionStatus,
                observeSubscriptionStatus =
                    fixture.observeSubscriptionStatus,
                onSubscriptionStatusUpdated =
                    fixture.onSubscriptionStatusUpdated,
                onRefreshSubscriptionStatus =
                    fixture.onRefreshSubscriptionStatus,
            )
        compose.setContent {
            DThemeWrapperModifier {
                SelectDateOfBirthBottomSheetView(
                    model,
                )
            }
        }
        onView(
                isAssignableFrom(
                    DDatePickerWheels::class.java,
                ),
            )
            .check { view, exception ->
                if (exception != null) throw exception
                val year =
                    (view as DDatePickerWheels).getChildAt(
                        2,
                    ) as NumberPicker
                val input =
                    (0 until year.childCount)
                        .map {
                            year.getChildAt(
                                it,
                            )
                        }
                        .filterIsInstance<EditText>()
                        .single()
                input.requestFocus()
                input.setText(
                    "2001",
                )
                input.clearFocus()
            }
        compose.waitUntil(
            5000,
        ) {
            model.state.value.date ==
                LocalDate.of(
                    2001,
                    2,
                    28,
                )
        }
        compose.runOnIdle {
            model.onDateChanged(
                today,
            )
        }
        onView(
                isAssignableFrom(
                    DDatePickerWheels::class.java,
                ),
            )
            .check { view, exception ->
                if (exception != null) throw exception
                val wheels = view as DDatePickerWheels
                assertEquals(
                    17,
                    (wheels.getChildAt(
                            0,
                        ) as NumberPicker)
                        .maxValue,
                )
                assertEquals(
                    11,
                    (wheels.getChildAt(
                            1,
                        ) as NumberPicker)
                        .maxValue,
                )
            }
        compose.runOnIdle {
            model.onDateChanged(
                today.minusYears(
                    100,
                ),
            )
        }
        onView(
                isAssignableFrom(
                    DDatePickerWheels::class.java,
                ),
            )
            .check { view, exception ->
                if (exception != null) throw exception
                val wheels = view as DDatePickerWheels
                assertEquals(
                    17,
                    (wheels.getChildAt(
                            0,
                        ) as NumberPicker)
                        .minValue,
                )
                assertEquals(
                    11,
                    (wheels.getChildAt(
                            1,
                        ) as NumberPicker)
                        .minValue,
                )
            }
    }
}
