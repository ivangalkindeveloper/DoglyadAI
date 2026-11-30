package com.medical.doglyad.ai.module.scan

import com.medical.doglyad.ai.domain.*
import com.medical.doglyad.ai.neuralmodel.*

object ScanFormPatch {
    fun apply(
        proposals: List<DNeuralUltrasoundVoiceFieldProposal>,
        form: UltrasoundExaminationDraftForm,
    ): UltrasoundExaminationDraftForm? {
        var result = form
        val seen = mutableSetOf<DNeuralUltrasoundVoiceFieldId>()
        for (proposal in proposals) {
            if (
                !seen.add(
                    proposal.id,
                )
            )
                return null
            result =
                when (proposal.id) {
                    DNeuralUltrasoundVoiceFieldId.examinationNumber ->
                        result.copy(
                            examinationNumber =
                                (proposal.value as? DNeuralVoiceFieldValue.Text)?.value
                                    ?: return null,
                        )
                    DNeuralUltrasoundVoiceFieldId.patientName ->
                        result.copy(
                            patientName =
                                (proposal.value as? DNeuralVoiceFieldValue.Text)?.value
                                    ?: return null,
                        )
                    DNeuralUltrasoundVoiceFieldId.patientGender ->
                        result.copy(
                            patientGender =
                                when (
                                    (proposal.value as? DNeuralVoiceFieldValue.Gender)?.value
                                        ?: return null
                                ) {
                                    DNeuralVoiceGender.male -> PatientGender.male
                                    DNeuralVoiceGender.female -> PatientGender.female
                                },
                        )
                    DNeuralUltrasoundVoiceFieldId.patientDateOfBirth ->
                        result.copy(
                            patientDateOfBirth =
                                (proposal.value as? DNeuralVoiceFieldValue.Date)?.value?.toString()
                                    ?: return null,
                        )
                    DNeuralUltrasoundVoiceFieldId.patientHeightCM ->
                        result.copy(
                            patientHeightCM =
                                (proposal.value as? DNeuralVoiceFieldValue.Number)
                                    ?.value
                                    ?.toString()
                                    ?: return null,
                        )
                    DNeuralUltrasoundVoiceFieldId.patientWeightKG ->
                        result.copy(
                            patientWeightKG =
                                (proposal.value as? DNeuralVoiceFieldValue.Number)
                                    ?.value
                                    ?.toString()
                                    ?: return null,
                        )
                    DNeuralUltrasoundVoiceFieldId.patientComplaints ->
                        result.copy(
                            patientComplaints =
                                (proposal.value as? DNeuralVoiceFieldValue.Text)?.value
                                    ?: return null,
                        )
                    DNeuralUltrasoundVoiceFieldId.examinationDescription ->
                        result.copy(
                            examinationDescription =
                                (proposal.value as? DNeuralVoiceFieldValue.Text)?.value
                                    ?: return null,
                        )
                    DNeuralUltrasoundVoiceFieldId.isPatientPreparedForExamination ->
                        result.copy(
                            isPatientPreparedForExamination =
                                (proposal.value as? DNeuralVoiceFieldValue.Boolean)?.value
                                    ?: return null,
                        )
                }
        }
        return result
    }
}
