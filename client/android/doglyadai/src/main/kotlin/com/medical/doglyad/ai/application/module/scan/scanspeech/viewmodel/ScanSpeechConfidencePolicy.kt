package com.medical.doglyad.ai.module.scanspeech

import com.medical.doglyad.ai.neuralmodel.*
import com.medical.doglyad.ai.speech.*

object ScanSpeechConfidencePolicy {

    private const val minimumQuoteConfidence = 0.7
    private const val minimumIdentifierConfidence = 0.85

    @Suppress(
        "UNUSED_PARAMETER",
    )
    fun plan(
        proposal: DNeuralUltrasoundDictationProposal,
        transcript: DSpeechTranscript,
        parsedText: String,
        noComplaintsPattern: String,
    ): ScanSpeechReviewPlan {
        val automatic = mutableListOf<DNeuralUltrasoundVoiceFieldProposal>()
        val uncertain = mutableListOf<DNeuralUltrasoundVoiceFieldProposal>()
        for (field in proposal.proposals) {
            if (
                canApplyAutomatically(
                    field,
                    proposal,
                    transcript,
                    parsedText,
                )
            )
                automatic.add(
                    field,
                )
            else
                uncertain.add(
                    field,
                )
        }
        return ScanSpeechReviewPlan(
            proposal,
            automatic,
            uncertain,
        )
    }

    private fun canApplyAutomatically(
        field: DNeuralUltrasoundVoiceFieldProposal,
        proposal: DNeuralUltrasoundDictationProposal,
        transcript: DSpeechTranscript,
        parsedText: String,
    ): Boolean {
        if (
            !transcript.isReadyForParsing ||
                parsedText != transcript.correctedText ||
                field.warnings.isNotEmpty()
        )
            return false
        if (!transcript.isFinal) {
            val quoteRange =
                uniqueRange(
                    field.sourceQuote,
                    parsedText,
                ) ?: return false
            val suffix =
                parsedText
                    .substring(
                        quoteRange.last + 1,
                    )
                    .trim()
            val quote = field.sourceQuote.trim()
            if (suffix.isEmpty() && quote.lastOrNull()?.let { it in ".!?;" } != true) return false
        }
        when (field.accuracy) {
            DNeuralVoiceFieldAccuracy.full -> Unit
            DNeuralVoiceFieldAccuracy.questionable -> return false
        }
        when (transcript.engine) {
            DSpeechEngine.tOne,
            DSpeechEngine.whisperKit -> return false
            DSpeechEngine.speechRecognizer -> Unit
        }
        when (proposal.fieldSources[field.id] ?: proposal.source) {
            DNeuralDictationProposalSource.labeledDictation -> Unit
            DNeuralDictationProposalSource.explicitFacts,
            DNeuralDictationProposalSource.localModel,
            DNeuralDictationProposalSource.serverModel -> return false
        }
        val evidence: String
        val threshold: Double
        when (field.id) {
            DNeuralUltrasoundVoiceFieldId.examinationNumber -> {
                val identifier =
                    (field.value as? DNeuralVoiceFieldValue.Text)?.value ?: return false
                val range =
                    uniqueRange(
                        identifier,
                        field.sourceQuote,
                    ) ?: return false
                if (
                    !hasWordBoundaries(
                        range,
                        field.sourceQuote,
                    )
                )
                    return false
                evidence = identifier
                threshold = minimumIdentifierConfidence
            }
            DNeuralUltrasoundVoiceFieldId.patientGender,
            DNeuralUltrasoundVoiceFieldId.patientWeightKG -> {
                evidence = field.sourceQuote
                threshold = minimumQuoteConfidence
            }
            DNeuralUltrasoundVoiceFieldId.patientName,
            DNeuralUltrasoundVoiceFieldId.patientDateOfBirth,
            DNeuralUltrasoundVoiceFieldId.patientHeightCM,
            DNeuralUltrasoundVoiceFieldId.patientComplaints,
            DNeuralUltrasoundVoiceFieldId.examinationDescription,
            DNeuralUltrasoundVoiceFieldId.isPatientPreparedForExamination -> return false
        }
        if (
            uniqueRange(
                field.sourceQuote,
                transcript.rawText,
            ) == null
        )
            return false
        val confidence =
            minimumConfidence(
                evidence,
                transcript.rawText,
                transcript.confidenceSpans,
            ) ?: return false
        return confidence >= threshold
    }

    fun hasReliableWhisperEvidence(
        quote: String,
        transcript: DSpeechTranscript,
    ): Boolean {
        val range =
            uniqueRange(
                quote,
                transcript.rawText,
            ) ?: return false
        val raw = transcript.rawText
        val covered = mutableSetOf<Int>()
        for (span in transcript.decodingSpans) {
            if (
                span.utf16Start < 0 ||
                    span.utf16Length <= 0 ||
                    span.utf16Start > raw.length ||
                    span.utf16Length > raw.length - span.utf16Start
            )
                return false
            val start =
                maxOf(
                    range.first,
                    span.utf16Start,
                )
            val end =
                minOf(
                    range.last + 1,
                    span.utf16Start + span.utf16Length,
                )
            if (start >= end) continue
            if (
                !span.averageLogProbability.isFinite() ||
                    span.averageLogProbability < -0.3 ||
                    span.isSpeechDetected == false ||
                    span.temperature != 0.0 ||
                    !span.compressionRatio.isFinite() ||
                    span.compressionRatio <= 0 ||
                    span.compressionRatio > 2.4 ||
                    !span.isStable(
                        raw.substring(
                            start,
                            end,
                        ),
                    )
            )
                return false
            val indices = start until end
            if (indices.any { it in covered }) return false
            covered.addAll(
                indices,
            )
        }
        for (offset in range) {
            val character = raw[offset]
            if (character.isSurrogate()) return false
            if (character.isWhitespace()) continue
            if (offset !in covered) return false
        }
        return covered.isNotEmpty()
    }

    fun minimumConfidence(
        quote: String,
        rawText: String,
        spans: List<DSpeechConfidenceSpan>,
    ): Double? {
        val range =
            uniqueRange(
                quote,
                rawText,
            ) ?: return null
        var minimum = 1.0
        var isEvidenceFound = false
        for (offset in range) {
            val character = rawText[offset]
            if (character.isSurrogate()) return null
            if (character.isWhitespace()) continue
            val covering =
                spans.filter {
                    it.utf16Start <= offset &&
                        offset.toLong() < it.utf16Start.toLong() + it.utf16Length &&
                        it.confidence.isFinite() &&
                        it.confidence in 0.0..1.0
                }
            if (covering.size != 1) return null
            minimum =
                minOf(
                    minimum,
                    covering.single().confidence,
                )
            isEvidenceFound = true
        }
        return if (isEvidenceFound) minimum else null
    }

    private fun uniqueRange(
        literal: String,
        text: String,
    ): IntRange? {
        if (literal.isEmpty()) return null
        val first =
            text.indexOf(
                literal,
            )
        if (
            first < 0 ||
                text.indexOf(
                    literal,
                    first + literal.length,
                ) >= 0
        )
            return null
        return first until first + literal.length
    }

    private fun hasWordBoundaries(
        range: IntRange,
        text: String,
    ): Boolean =
        (range.first == 0 ||
            !Character.isLetterOrDigit(
                text.codePointBefore(
                    range.first,
                ),
            )) &&
            (range.last + 1 == text.length ||
                !Character.isLetterOrDigit(
                    text.codePointAt(
                        range.last + 1,
                    ),
                ))
}
