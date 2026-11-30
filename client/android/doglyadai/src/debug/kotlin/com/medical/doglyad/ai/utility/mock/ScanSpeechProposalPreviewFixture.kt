package com.medical.doglyad.ai.utility.mock

import com.medical.doglyad.ai.module.scanspeech.ScanSpeechReviewProposalState
import com.medical.doglyad.ai.neuralmodel.*

class ScanSpeechProposalPreviewFixture {
    val state: ScanSpeechReviewProposalState
    private val automaticFieldIds: Set<DNeuralUltrasoundVoiceFieldId>

    constructor(
        scenario: Scenario,
        isSelected: Boolean = false,
    ) {
        val patientName =
            DNeuralUltrasoundVoiceFieldProposal(
                DNeuralUltrasoundVoiceFieldId.patientName,
                DNeuralVoiceFieldValue.Text(
                    "Иванов Иван Иванович",
                ),
                "Пациент Иванов Иван Иванович.",
                DNeuralVoiceFieldAccuracy.questionable,
            )
        val measurement =
            DNeuralUltrasoundVoiceFieldProposal(
                DNeuralUltrasoundVoiceFieldId
                    .patientHeightCM,
                DNeuralVoiceFieldValue.Number(
                    175.0,
                ),
                "Рост метр семьдесят пять, то есть сто семьдесят пять сантиметров.",
                warnings =
                    listOf(
                        DNeuralVoiceProposalWarning
                            .numberMismatch,
                        DNeuralVoiceProposalWarning
                            .unitMismatch,
                    ),
            )
        val clinicalText =
            DNeuralUltrasoundVoiceFieldProposal(
                DNeuralUltrasoundVoiceFieldId
                    .examinationDescription,
                DNeuralVoiceFieldValue.Text(
                    "Правая почка обычных размеров, контуры ровные, чёткие. В нижней чашечке определяется гиперэхогенное включение до 4 мм с акустической тенью. Чашечно-лоханочная система не расширена.",
                ),
                "Левая почка обычных размеров, контуры ровные, чёткие. Конкрементов и расширения чашечно-лоханочной системы нет. Правую почку пока не оценивали.",
                warnings =
                    listOf(
                        DNeuralVoiceProposalWarning
                            .sideMismatch,
                        DNeuralVoiceProposalWarning
                            .negationMismatch,
                        DNeuralVoiceProposalWarning
                            .textChanged,
                    ),
            )
        val reviewProposals =
            when (scenario) {
                Scenario.patientNotPrepared ->
                    listOf(
                        DNeuralUltrasoundVoiceFieldProposal(
                            DNeuralUltrasoundVoiceFieldId
                                .isPatientPreparedForExamination,
                            DNeuralVoiceFieldValue.Boolean(
                                false,
                            ),
                            "Пациент не подготовлен к исследованию.",
                        ),
                    )
                Scenario.patientName ->
                    listOf(
                        patientName,
                    )
                Scenario.measurement,
                Scenario.partialResult ->
                    listOf(
                        measurement,
                    )
                Scenario.clinicalText ->
                    listOf(
                        clinicalText,
                    )
                Scenario.multipleFields ->
                    listOf(
                        patientName,
                        measurement,
                        clinicalText,
                    )
                Scenario.empty -> emptyList()
            }
        val automaticProposals =
            when (scenario) {
                Scenario.multipleFields,
                Scenario.partialResult ->
                    listOf(
                        DNeuralUltrasoundVoiceFieldProposal(
                            DNeuralUltrasoundVoiceFieldId
                                .examinationNumber,
                            DNeuralVoiceFieldValue.Text(
                                "00123",
                            ),
                            "Номер исследования ноль ноль сто двадцать три.",
                        ),
                        DNeuralUltrasoundVoiceFieldProposal(
                            DNeuralUltrasoundVoiceFieldId
                                .patientGender,
                            DNeuralVoiceFieldValue.Gender(
                                DNeuralVoiceGender.male,
                            ),
                            "Пол мужской.",
                        ),
                    )
                else -> emptyList()
            }
        val selectedFieldIds =
            if (isSelected) reviewProposals.map { it.id }.toSet()
            else
                when (scenario) {
                    Scenario.multipleFields ->
                        setOf(
                            DNeuralUltrasoundVoiceFieldId
                                .patientName,
                        )
                    else -> emptySet()
                }
        state =
            ScanSpeechReviewProposalState(
                DNeuralUltrasoundDictationProposal(
                    DNeuralDictationProposalSource
                        .serverModel,
                    automaticProposals + reviewProposals,
                ),
                reviewProposals,
                selectedFieldIds,
            )
        automaticFieldIds = automaticProposals.map { it.id }.toSet()
    }

    enum class Scenario {
        patientNotPrepared,
        patientName,
        measurement,
        clinicalText,
        multipleFields,
        partialResult,
        empty,
    }
}
