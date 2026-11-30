package com.medical.doglyad.ai.tests

import com.medical.doglyad.ai.module.scanspeech.*
import com.medical.doglyad.ai.neuralmodel.*
import com.medical.doglyad.ai.speech.*
import java.util.Locale
import org.junit.Assert.*
import org.junit.Test

class SpeechConfidencePolicyTest constructor() {
    private val field =
        DNeuralUltrasoundVoiceFieldProposal(
            DNeuralUltrasoundVoiceFieldId.patientWeightKG,
            DNeuralVoiceFieldValue.Number(
                70.0,
            ),
            "Weight 70 kg",
        )
    private val proposal =
        DNeuralUltrasoundDictationProposal(
            DNeuralDictationProposalSource.labeledDictation,
            listOf(
                field,
            ),
            emptyMap(),
        )
    private val transcript =
        DSpeechTranscript(
            "Weight 70 kg",
            "Weight 70 kg",
            Locale.ENGLISH,
            DSpeechEngine.speechRecognizer,
            DSpeechCompletion.finished,
            listOf(
                DSpeechConfidenceSpan(
                    0,
                    12,
                    .95,
                ),
            ),
        )

    @Test
    fun tOneAlwaysRequiresConfirmationEvenForFullAccuracyFields() {
        val plan =
            ScanSpeechConfidencePolicy.plan(
                proposal,
                transcript.copy(
                    engine = DSpeechEngine.tOne,
                ),
                transcript.correctedText,
                "",
            )
        assertTrue(
            plan.automatic.isEmpty(),
        )
        assertEquals(
            listOf(
                field,
            ),
            plan.uncertain,
        )
        assertEquals(
            ScanSpeechReviewDecision.reviewProposals,
            plan.decision,
        )
    }

    @Test
    fun whisperKitRequiresConfirmationEvenIfWordConfidenceIsSupplied() {
        val plan =
            ScanSpeechConfidencePolicy.plan(
                proposal,
                transcript.copy(
                    engine = DSpeechEngine.whisperKit,
                ),
                transcript.correctedText,
                "",
            )
        assertTrue(
            plan.automatic.isEmpty(),
        )
        assertEquals(
            listOf(
                field,
            ),
            plan.uncertain,
        )
        assertEquals(
            ScanSpeechReviewDecision.reviewProposals,
            plan.decision,
        )
    }

    @Test
    fun absentWordConfidenceDoesNotGrantAutomaticApplication() {
        val plan =
            ScanSpeechConfidencePolicy.plan(
                proposal,
                transcript.copy(
                    confidenceSpans = emptyList(),
                ),
                transcript.correctedText,
                "",
            )
        assertTrue(
            plan.automatic.isEmpty(),
        )
        assertEquals(
            listOf(
                field,
            ),
            plan.uncertain,
        )
    }

    @Test
    fun anInterruptedTrailingFieldIsReviewedWhileAnEarlierCompleteFieldCanBeApplied() {
        val interrupted =
            transcript.copy(
                completion = DSpeechCompletion.interrupted,
            )
        assertTrue(
            ScanSpeechConfidencePolicy.plan(
                    proposal,
                    interrupted,
                    interrupted.correctedText,
                    "",
                )
                .automatic
                .isEmpty(),
        )
        val earlier =
            interrupted.copy(
                rawText =
                    transcript.rawText + ". Next field",
                correctedText =
                    transcript.correctedText + ". Next field",
            )
        assertEquals(
            listOf(
                field,
            ),
            ScanSpeechConfidencePolicy.plan(
                    proposal,
                    earlier,
                    earlier.correctedText,
                    "",
                )
                .automatic,
        )
    }

    @Test
    fun editedTranscriptOrModelGeneratedFieldsCannotReuseAcousticConfidence() {
        assertTrue(
            ScanSpeechConfidencePolicy.plan(
                    proposal,
                    transcript,
                    "Weight 75 kg",
                    "",
                )
                .automatic
                .isEmpty(),
        )
        val generated =
            proposal.copy(
                source =
                    DNeuralDictationProposalSource.localModel,
            )
        assertTrue(
            ScanSpeechConfidencePolicy.plan(
                    generated,
                    transcript,
                    transcript.correctedText,
                    "",
                )
                .automatic
                .isEmpty(),
        )
    }

    @Test
    fun ambiguousOrIncompleteConfidenceCoverageIsRejected() {
        assertNull(
            ScanSpeechConfidencePolicy.minimumConfidence(
                "70",
                "70 70",
                listOf(
                    DSpeechConfidenceSpan(
                        0,
                        5,
                        .99,
                    ),
                ),
            ),
        )
        assertNull(
            ScanSpeechConfidencePolicy.minimumConfidence(
                "70",
                "70",
                listOf(
                    DSpeechConfidenceSpan(
                        0,
                        1,
                        .99,
                    ),
                ),
            ),
        )
        assertNull(
            ScanSpeechConfidencePolicy.minimumConfidence(
                "70",
                "70",
                listOf(
                    DSpeechConfidenceSpan(
                        0,
                        2,
                        .99,
                    ),
                    DSpeechConfidenceSpan(
                        1,
                        1,
                        .99,
                    ),
                ),
            ),
        )
        assertNull(
            ScanSpeechConfidencePolicy.minimumConfidence(
                "70",
                "70",
                listOf(
                    DSpeechConfidenceSpan(
                        0,
                        2,
                        Double.NaN,
                    ),
                ),
            ),
        )
    }

    @Test
    fun decodingStabilityPreservesNumberBoundariesAndNegation() {
        val span =
            DSpeechDecodingSpan(
                0,
                8,
                -.1,
                0.0,
                1.0,
                "No mass 70 mm",
            )
        assertTrue(
            span.isStable(
                "No mass",
            ),
        )
        assertFalse(
            span.isStable(
                "7 mm",
            ),
        )
        assertFalse(
            span.isStable(
                "Yes mass",
            ),
        )
    }

    @Test
    fun cancelledTranscriptsCannotBeParsedAndEmptyResultsReturnToTextReview() {
        assertFalse(
            transcript
                .copy(
                    completion = DSpeechCompletion.cancelled,
                )
                .isReadyForParsing,
        )
        assertTrue(
            ScanSpeechConfidencePolicy.plan(
                    proposal,
                    transcript.copy(
                        completion =
                            DSpeechCompletion.cancelled,
                    ),
                    transcript.correctedText,
                    "",
                )
                .automatic
                .isEmpty(),
        )
        assertEquals(
            ScanSpeechReviewDecision.reviewTranscript,
            ScanSpeechReviewPlan(
                    proposal.copy(
                        proposals = emptyList(),
                    ),
                    emptyList(),
                    emptyList(),
                )
                .decision,
        )
    }
}
