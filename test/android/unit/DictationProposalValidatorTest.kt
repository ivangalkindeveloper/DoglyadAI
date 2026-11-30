package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.neuralmodel.*
import com.medical.doglyad.ai.neuralmodel.DNeuralUltrasoundVoiceFieldId.*
import com.medical.doglyad.ai.neuralmodel.DNeuralVoiceProposalWarning.*
import java.time.LocalDate
import org.junit.Assert.*
import org.junit.Test

class DictationProposalValidatorTest constructor() {
    private val english =
        NeuralLocalizationFixture(
            "en",
        )
    private val russian =
        NeuralLocalizationFixture(
            "ru",
        )

    @Test
    fun changedSideAndLostNegationNeedReview() {
        assertTrue(
            warnings(
                    examinationDescription,
                    "Левая почка 12 мм",
                    "Правая почка 12 мм",
                    russian,
                )
                .contains(
                    sideMismatch,
                ),
        )
        assertTrue(
            warnings(
                    examinationDescription,
                    "Free fluid",
                    "No free fluid",
                )
                .contains(
                    negationMismatch,
                ),
        )
    }

    @Test
    fun changedNegationScopeRetainsTheTextWarning() {
        assertTrue(
            warnings(
                    examinationDescription,
                    "Aortic valve without regurgitation. Mitral valve with regurgitation.",
                    "Mitral valve without regurgitation. Aortic valve with regurgitation.",
                )
                .contains(
                    textChanged,
                ),
        )
    }

    @Test
    fun numbersUnitsAndNumberUnitPairsAreComparedIndependently() {
        val number =
            warnings(
                examinationDescription,
                "Right kidney 14 mm",
                "Right kidney 12 mm",
            )
        assertTrue(
            numberMismatch in number,
        )
        assertFalse(
            unitMismatch in number,
        )
        assertTrue(
            unitMismatch in
                warnings(
                    examinationDescription,
                    "Right kidney 12 cm",
                    "Right kidney 12 mm",
                ),
        )
        assertTrue(
            unitMismatch in
                warnings(
                    examinationDescription,
                    "12 cm and 5 mm",
                    "12 mm and 5 cm",
                ),
        )
    }

    @Test
    fun correctionOutsideTheExactQuoteAndSpokenCorrectionsNeedReview() {
        assertTrue(
            ambiguousDictation in
                warnings(
                    examinationDescription,
                    "15 mm",
                    "15 mm",
                    text = "Right kidney 12, no, 15 mm.",
                ),
        )
        assertTrue(
            ambiguousDictation in
                warnings(
                    examinationDescription,
                    "middle cerebral artery: sixty five, no, sixty two centimeters per second",
                    "middle cerebral artery: sixty five, no, sixty two centimeters per second",
                ),
        )
        assertTrue(
            ambiguousDictation in
                warnings(
                    examinationDescription,
                    "общая сонная артерия: восемь, нет, пять миллиметров",
                    "общая сонная артерия: восемь, нет, пять миллиметров",
                    russian,
                ),
        )
    }

    @Test
    fun aPartialFindingNeedsReviewButTheWholeFindingDoesNot() {
        val text =
            "On ultrasound, mucosal thickening: three millimeters. No additional abnormality."
        assertTrue(
            ambiguousDictation in
                warnings(
                    examinationDescription,
                    "mucosal thickening: three millimeters",
                    "On ultrasound, mucosal thickening: three millimeters",
                    text = text,
                ),
        )
        assertFalse(
            ambiguousDictation in
                warnings(
                    examinationDescription,
                    "mucosal thickening: three millimeters. No additional abnormality.",
                    text,
                    text = text,
                ),
        )
    }

    @Test
    fun nextNegativeFieldDoesNotBecomeACorrection() {
        assertFalse(
            ambiguousDictation in
                warnings(
                    examinationDescription,
                    "Right kidney 12 mm",
                    "Right kidney 12 mm",
                    text =
                        "Right kidney 12 mm; no complaints",
                ),
        )
        assertTrue(
            ambiguousDictation in
                warnings(
                    examinationDescription,
                    "Правая почка 12 мм",
                    "Правая почка 12 мм",
                    russian,
                    "Правая почка 12 мм; нет, левая почка 14 мм",
                ),
        )
    }

    @Test
    fun fetalSexDoesNotEstablishPatientSex() {
        assertTrue(
            genderUnverified in
                warnings(
                    patientGender,
                    "male",
                    "male",
                    text = "The fetus is male",
                ),
        )
        assertFalse(
            genderUnverified in
                warnings(
                    patientGender,
                    "female",
                    "female",
                    text =
                        "The patient's recorded sex is female",
                ),
        )
    }

    @Test
    fun measurementsRequireCompatibleUnitsAndCheckConversions() {
        assertFalse(
            numberMismatch in
                warnings(
                    patientHeightCM,
                    "175",
                    "height is 1.75 meters",
                ),
        )
        assertTrue(
            unitMismatch in
                warnings(
                    patientHeightCM,
                    "175",
                    "height is 175",
                ),
        )
        assertFalse(
            numberMismatch in
                warnings(
                    patientWeightKG,
                    "70",
                    "weight 70000 grams",
                ),
        )
    }

    @Test
    fun spokenIdentifiersRetainLeadingZerosAndRejectMeasurements() {
        assertFalse(
            identifierMismatch in
                warnings(
                    examinationNumber,
                    "0072",
                    "examination number zero zero seven two",
                ),
        )
        assertTrue(
            identifierMismatch in
                warnings(
                    examinationNumber,
                    "72",
                    "examination number 72 mm",
                ),
        )
    }

    @Test
    fun completeDatesRejectImpossibleDaysAndPreserveSpokenDigitGroups() {
        assertEquals(
            LocalDate.of(
                1972,
                8,
                2,
            ),
            DNeuralUltrasoundDictationSpokenBirthDate.parse(
                "date of birth 1972-0802",
                english.locale,
                english.localization,
            ),
        )
        try {
            DNeuralVoiceFieldValue.parse(
                patientDateOfBirth,
                "2023-02-29",
                english.locale,
                english.localization,
            )
            fail(
                "Invalid date accepted",
            )
        } catch (
        error: DNeuralUltrasoundDictationProposalError,
        ) {
            assertEquals(
                DNeuralUltrasoundDictationProposalError.Code
                    .invalidValue,
                error.code,
            )
        }
    }

    @Test
    fun anyWarningMakesAProposalQuestionable() {
        val proposal =
            DNeuralUltrasoundVoiceFieldProposal(
                patientName,
                DNeuralVoiceFieldValue.Text(
                    "Patient",
                ),
                "Patient",
                DNeuralVoiceFieldAccuracy.full,
                listOf(
                    textChanged,
                ),
            )
        assertEquals(
            DNeuralVoiceFieldAccuracy.questionable,
            proposal.accuracy,
        )
    }

    private fun warnings(
        field: DNeuralUltrasoundVoiceFieldId,
        value: String,
        quote: String,
        fixture: NeuralLocalizationFixture = english,
        text: String = quote,
    ): List<DNeuralVoiceProposalWarning> =
        DNeuralUltrasoundDictationProposalValidator.warnings(
            field,
            DNeuralVoiceFieldValue.parse(
                field,
                value,
                fixture.locale,
                fixture.localization,
            ),
            quote,
            fixture.request(
                text,
            ),
        )
}
