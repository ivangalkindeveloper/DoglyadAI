package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.ui.*
import org.junit.Assert.*
import org.junit.Test

class DTextFieldControllerTest constructor() {
    @Test
    fun restoredTextIsPreservedAndValidatedWhenTheLimitHasChanged() {
        val inputTextController =
            DTextFieldController(
                formatters =
                    listOf(
                        DTextFieldMaxLengthFormatter(
                            3,
                        ),
                    ),
                validators =
                    listOf(
                        DTextFieldLengthValidator(
                            0..3,
                            "too long",
                        ),
                    ),
            )
        inputTextController.restoreText(
            "старый текст",
        )
        assertEquals(
            "старый текст",
            inputTextController.text,
        )
        assertTrue(
            inputTextController.isError,
        )
        assertEquals(
            "too long",
            inputTextController.errorText,
        )
        inputTextController.setText(
            "новый",
        )
        assertEquals(
            "нов",
            inputTextController.text,
        )
        assertFalse(
            inputTextController.isError,
        )
    }

    @Test
    fun errorsAppearOnValidationAndUpdateDuringEditing() {
        val inputTextController =
            DTextFieldController(
                isRequired = true,
                validators =
                    listOf(
                        DTextFieldIntRangeValidator(
                            1..10,
                            "range",
                        ),
                    ),
            )
        assertFalse(
            inputTextController.isError,
        )
        assertFalse(
            inputTextController.validate(),
        )
        assertNull(
            inputTextController.errorText,
        )
        inputTextController.setText(
            "11",
        )
        assertEquals(
            "range",
            inputTextController.errorText,
        )
        inputTextController.setText(
            "5",
        )
        assertFalse(
            inputTextController.isError,
        )
        inputTextController.clear()
        assertNull(
            inputTextController.value,
        )
        assertFalse(
            inputTextController.isError,
        )
    }

    @Test
    fun formattingDoesNotSplitUnicodeGraphemes() {
        val formatter =
            DTextFieldMaxLengthFormatter(
                2,
            )
        val text = "е\u0308👨‍👩‍👧‍👦tail"
        assertEquals(
            "е\u0308👨‍👩‍👧‍👦",
            formatter.format(
                "",
                text,
            ),
        )
        assertNull(
            DTextFieldLengthValidator(
                    2..2,
                    "length",
                )
                .errorText(
                    "е\u0308👨‍👩‍👧‍👦",
                ),
        )
    }

    @Test
    fun decimalFilteringMatchesTheIosIncrementalRules() {
        val formatter =
            DTextFieldDecimalFormatter(
                isNegativeAllowed = true,
                maxFractionLength = 2,
            )
        assertEquals(
            "-0.12",
            formatter.format(
                "",
                "-,12.34 см",
            ),
        )
        assertEquals(
            "1234",
            DTextFieldDecimalFormatter(
                    maxFractionLength = 0,
                )
                .format(
                    "",
                    "12.34",
                ),
        )
        assertEquals(
            "12",
            DTextFieldIntegerFormatter()
                .format(
                    "",
                    "١٢12кг",
                ),
        )
    }

    @Test
    fun emailFormattingAndValidationUseTheSameContract() {
        val formatter = DTextFieldEmailFormatter()
        val validator =
            DTextFieldEmailValidator(
                "email",
            )
        assertEquals(
            "doctor+tag@example.com",
            formatter.format(
                "",
                " doctor+tag @example.com ",
            ),
        )
        assertNull(
            validator.errorText(
                "doctor+tag@example.com",
            ),
        )
        assertEquals(
            "email",
            validator.errorText(
                "doctor..tag@example.com",
            ),
        )
        assertEquals(
            "email",
            validator.errorText(
                "doctor@-example.com",
            ),
        )
        assertNull(
            validator.errorText(
                null,
            ),
        )
    }

    @Test
    fun focusValidationVisitsEveryFieldAndReturnsTheFirstFailure() {
        val firstTextController =
            DTextFieldController(
                isRequired = true,
            )
        val secondTextController =
            DTextFieldController(
                isRequired = true,
            )
        val validator =
            object : DTextFieldFocusValidatingInterface<String> {
                override val focusList =
                    listOf(
                        DTextFieldFocusValidationItem(
                            "first",
                            firstTextController,
                        ),
                        DTextFieldFocusValidationItem(
                            "second",
                            secondTextController,
                        ),
                    )
            }
        assertEquals(
            "first",
            validator.firstInvalidFocus(),
        )
        assertTrue(
            firstTextController.isError,
        )
        assertTrue(
            secondTextController.isError,
        )
    }
}
