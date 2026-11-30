package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.neuralmodel.*
import com.medical.doglyad.ai.neuralmodel.DNeuralUltrasoundVoiceFieldId.*
import java.io.IOException
import kotlinx.coroutines.*
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.SerializationException
import kotlinx.serialization.json.Json
import org.junit.Assert.*
import org.junit.Test

class DictationModelCompositionTest constructor() {
    private val fixture =
        NeuralLocalizationFixture(
            "en",
        )

    @Test
    fun localAndServerModelsUseTheSameProposalValidationAndReconciliation() = runTest {
        val request =
            fixture
                .request(
                    "Patient: Jane Smith; Weight: 68 kg; Examination description: Right kidney 12 mm.",
                )
                .copy(
                    selectedNeuralModelId = "model",
                )
        val items =
            listOf(
                DNeuralUltrasoundProposalGenerationItem(
                    patientName,
                    "Jane Smith",
                    "Patient: Jane Smith",
                ),
                DNeuralUltrasoundProposalGenerationItem(
                    patientWeightKG,
                    "68",
                    "Weight: 68 kg",
                ),
            )
        val generator =
            NeuralProposalGeneratorDouble(
                DNeuralUltrasoundProposalGenerationResponse(
                    items,
                ),
            )
        val local =
            DNeuralUltrasoundModelGeminiNano(
                    generator,
                )
                .parseProposals(
                    request,
                )
        var serverCalls = 0
        val server =
            DNeuralUltrasoundModelServer { model, type, text ->
                    serverCalls++
                    assertEquals(
                        request.selectedNeuralModelId,
                        model,
                    )
                    assertEquals(
                        request.examinationTypeId,
                        type,
                    )
                    assertEquals(
                        request.text,
                        text,
                    )
                    DNeuralUltrasoundVoiceFormParseResponseDTO(
                        items.map {
                            DNeuralUltrasoundVoiceFieldProposalDTO(
                                it.fieldId,
                                it.value,
                                it.sourceQuote,
                                it.accuracy,
                            )
                        },
                    )
                }
                .parseProposals(
                    request,
                )
        assertEquals(
            local.proposals,
            server.proposals,
        )
        assertEquals(
            DNeuralDictationProposalSource.localModel,
            local.source,
        )
        assertEquals(
            DNeuralDictationProposalSource.serverModel,
            server.source,
        )
        assertEquals(
            1,
            generator.calls,
        )
        assertEquals(
            1,
            serverCalls,
        )
    }

    @Test
    fun localFailureRetainsOnlyDeterministicProposalsWithoutUploading() = runTest {
        val generator =
            NeuralProposalGeneratorDouble(
                failure =
                    IOException(
                        "native generation failed",
                    ),
            )
        val result =
            DNeuralUltrasoundModelGeminiNano(
                    generator,
                )
                .parseProposals(
                    fixture.request(
                        "Patient: Jane Smith; Weight: 68 kg",
                    ),
                )
        assertEquals(
            1,
            generator.calls,
        )
        assertEquals(
            DNeuralDictationProposalSource.labeledDictation,
            result.source,
        )
        assertEquals(
            setOf(
                patientName,
                patientWeightKG,
            ),
            result.proposals.map { it.id }.toSet(),
        )
    }

    @Test
    fun cancellationNeverUsesTheDeterministicFallback() = runTest {
        val generator =
            NeuralProposalGeneratorDouble(
                failure =
                    CancellationException(
                        "cancel",
                    ),
            )
        try {
            DNeuralUltrasoundModelGeminiNano(
                    generator,
                )
                .parseProposals(
                    fixture.request(
                        "Patient: Jane Smith",
                    ),
                )
            fail(
                "Cancellation lost",
            )
        } catch (
        _: CancellationException,
        ) {}
    }

    @Test
    fun duplicateAndUnallowedFieldsRejectTheGeneratedResponse() {
        val item =
            DNeuralUltrasoundProposalGenerationItem(
                patientName,
                "Jane Smith",
                "Patient: Jane Smith",
            )
        val request =
            fixture.request(
                "Patient: Jane Smith",
            )
        try {
            DNeuralUltrasoundProposalProcessor.validate(
                DNeuralUltrasoundProposalGenerationResponse(
                    listOf(
                        item,
                        item,
                    ),
                ),
                request,
            )
            fail(
                "Duplicate accepted",
            )
        } catch (
        error: DNeuralUltrasoundDictationProposalError,
        ) {
            assertEquals(
                DNeuralUltrasoundDictationProposalError.Code
                    .duplicateField,
                error.code,
            )
        }
        try {
            DNeuralUltrasoundProposalProcessor.validate(
                DNeuralUltrasoundProposalGenerationResponse(
                    listOf(
                        item,
                    ),
                ),
                request.copy(
                    allowedFields =
                        listOf(
                            patientWeightKG,
                        ),
                ),
            )
            fail(
                "Unallowed field accepted",
            )
        } catch (
        error: DNeuralUltrasoundDictationProposalError,
        ) {
            assertEquals(
                DNeuralUltrasoundDictationProposalError.Code
                    .fieldNotAllowed,
                error.code,
            )
        }
    }

    @Test
    fun inventedNameAndMeasurementWithoutItsCueAreNotOffered() {
        val response =
            DNeuralUltrasoundProposalGenerationResponse(
                listOf(
                    DNeuralUltrasoundProposalGenerationItem(
                        patientName,
                        "Jane Smith",
                        "Jane Smith",
                    ),
                    DNeuralUltrasoundProposalGenerationItem(
                        patientHeightCM,
                        "12",
                        "12 cm",
                    ),
                ),
            )
        val result =
            DNeuralUltrasoundProposalProcessor.validate(
                response,
                fixture.request(
                    "Signed by Jane Smith. Right kidney 12 cm.",
                ),
            )
        assertTrue(
            result.proposals.isEmpty(),
        )
    }

    @Test
    fun disconnectedEvidenceCannotBeReassembledIntoAQuote() {
        val item =
            DNeuralUltrasoundProposalGenerationItem(
                examinationDescription,
                "Right kidney 12 mm. No fluid.",
                "Right kidney 12 mm. No fluid.",
            )
        val result =
            DNeuralUltrasoundProposalProcessor.validate(
                DNeuralUltrasoundProposalGenerationResponse(
                    listOf(
                        item,
                    ),
                ),
                fixture.request(
                    "Right kidney 12 mm. Left kidney 15 mm. No fluid.",
                ),
            )
        assertTrue(
            result.proposals.isEmpty(),
        )
    }

    @Test
    fun clinicalDisagreementRetainsTheGeneratedValueAndRequiresReview() {
        val request =
            fixture.request(
                "On ultrasound right kidney 12 mm",
            )
        val existing =
            DNeuralUltrasoundVoiceFieldProposal(
                examinationDescription,
                DNeuralVoiceFieldValue.Text(
                    "right kidney 12 mm",
                ),
                request.text,
            )
        val proposed =
            DNeuralUltrasoundVoiceFieldProposal(
                examinationDescription,
                DNeuralVoiceFieldValue.Text(
                    "right kidney 14 mm",
                ),
                request.text,
            )
        val result =
            DNeuralUltrasoundDictationProposalReconciler
                .reconcile(
                    request,
                    null,
                    listOf(
                        existing,
                    ),
                    DNeuralUltrasoundDictationProposal(
                        DNeuralDictationProposalSource
                            .localModel,
                        listOf(
                            proposed,
                        ),
                    ),
                )
        assertEquals(
            proposed.value,
            result.proposals.single().value,
        )
        assertEquals(
            DNeuralVoiceFieldAccuracy.questionable,
            result.proposals.single().accuracy,
        )
        assertTrue(
            DNeuralVoiceProposalWarning.ambiguousDictation in
                result.proposals.single().warnings,
        )
        assertTrue(
            DNeuralVoiceProposalWarning.textChanged in
                result.proposals.single().warnings,
        )
    }

    @Test
    fun backendMeasurementsAreNumbersAndIdentifiersRemainStrings() {
        val response =
            Json.decodeFromString<
                DNeuralUltrasoundVoiceFormParseResponseDTO
            >(
                """{"proposals":[{"fieldId":"examination_number","value":"0072","evidence":"study 0072","accuracy":"full"},{"fieldId":"patient_weight_kg","value":68.5,"evidence":"weight 68.5 kg","accuracy":"questionable"}]}""",
            )
        assertEquals(
            "0072",
            response.proposals[0].value,
        )
        assertEquals(
            "68.5",
            response.proposals[1].value,
        )
        for (invalid in
            listOf(
                """{"fieldId":"patient_weight_kg","value":"68","evidence":"weight 68 kg","accuracy":"full"}""",
                """{"fieldId":"examination_number","value":72,"evidence":"study 72","accuracy":"full"}""",
            )) {
            try {
                Json.decodeFromString<
                    DNeuralUltrasoundVoiceFieldProposalDTO
                >(
                    invalid,
                )
                fail(
                    "Invalid transport type accepted",
                )
            } catch (
            _: SerializationException,
            ) {}
        }
    }
}
