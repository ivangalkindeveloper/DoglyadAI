package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.module.scan.ScanFormPatch
import com.medical.doglyad.ai.neuralmodel.*
import org.junit.Assert.*
import org.junit.Test

class ScanFormPatchTest constructor() {
    private val form =
        UltrasoundExaminationDraftForm(
            "1",
            "Patient",
            PatientGender.male,
            "1990-01-01",
            "",
            "",
            "",
            "Description",
            true,
        )

    @Test
    fun duplicateFieldRejectsTheWholePatch() {
        val first =
            proposal(
                DNeuralUltrasoundVoiceFieldId.patientName,
                DNeuralVoiceFieldValue.Text(
                    "New",
                ),
            )
        assertNull(
            ScanFormPatch.apply(
                listOf(
                    first,
                    first,
                ),
                form,
            ),
        )
        assertEquals(
            "Patient",
            form.patientName,
        )
    }

    @Test
    fun wrongTypedValueDoesNotPartiallyApplyEarlierProposals() {
        assertNull(
            ScanFormPatch.apply(
                listOf(
                    proposal(
                        DNeuralUltrasoundVoiceFieldId
                            .patientName,
                        DNeuralVoiceFieldValue.Text(
                            "New",
                        ),
                    ),
                    proposal(
                        DNeuralUltrasoundVoiceFieldId
                            .patientWeightKG,
                        DNeuralVoiceFieldValue.Text(
                            "50",
                        ),
                    ),
                ),
                form,
            ),
        )
    }

    @Test
    fun patchPreservesUnmentionedFieldsAndConvertsAllTypedValues() {
        val result =
            ScanFormPatch.apply(
                listOf(
                    proposal(
                        DNeuralUltrasoundVoiceFieldId
                            .patientName,
                        DNeuralVoiceFieldValue.Text(
                            "New",
                        ),
                    ),
                    proposal(
                        DNeuralUltrasoundVoiceFieldId
                            .patientGender,
                        DNeuralVoiceFieldValue.Gender(
                            DNeuralVoiceGender.female,
                        ),
                    ),
                    proposal(
                        DNeuralUltrasoundVoiceFieldId
                            .patientDateOfBirth,
                        DNeuralVoiceFieldValue.Date(
                            java.time.LocalDate.of(
                                1988,
                                2,
                                29,
                            ),
                        ),
                    ),
                    proposal(
                        DNeuralUltrasoundVoiceFieldId
                            .patientHeightCM,
                        DNeuralVoiceFieldValue.Number(
                            165.0,
                        ),
                    ),
                    proposal(
                        DNeuralUltrasoundVoiceFieldId
                            .isPatientPreparedForExamination,
                        DNeuralVoiceFieldValue.Boolean(
                            false,
                        ),
                    ),
                ),
                form,
            )!!
        assertEquals(
            "1",
            result.examinationNumber,
        )
        assertEquals(
            "Description",
            result.examinationDescription,
        )
        assertEquals(
            "New",
            result.patientName,
        )
        assertEquals(
            PatientGender.female,
            result.patientGender,
        )
        assertEquals(
            "1988-02-29",
            result.patientDateOfBirth,
        )
        assertEquals(
            "165.0",
            result.patientHeightCM,
        )
        assertFalse(
            result.isPatientPreparedForExamination,
        )
    }

    @Test
    fun emptyPatchPreservesTheForm() {
        assertEquals(
            form,
            ScanFormPatch.apply(
                emptyList(),
                form,
            ),
        )
    }

    private fun proposal(
        id: DNeuralUltrasoundVoiceFieldId,
        value: DNeuralVoiceFieldValue,
    ): DNeuralUltrasoundVoiceFieldProposal =
        DNeuralUltrasoundVoiceFieldProposal(
            id,
            value,
            "source",
            DNeuralVoiceFieldAccuracy.full,
        )
}
