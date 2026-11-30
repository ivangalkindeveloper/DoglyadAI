@testable import DoglyadAI
@testable import DoglyadAINeuralModel
import DoglyadAISpeech
import Foundation
import Testing

struct ScanSpeechConfidencePolicyTests {
    private let text = "номер исследования: 123; пол: мужчина; дата рождения: 28.03.1994; вес: 72 кг; жалобы: нет"

    init() {}

    @Test(
        "A model correction remains visible in physician review with its original quote",
    )
    func modelCorrectionIsRetainedInReview() throws {
        let raw = "Описание исследования: эхагенная взвесь."
        let locale = Locale(
            identifier: "ru",
        )
        let proposal = try DNeuralUltrasoundProposalProcessor(
            request: DNeuralUltrasoundDictationParseRequest(
                text: raw,
                examinationTypeId: "bladder",
                examinationTypeTitle: "Unit-test examination",
                locale: locale,
                allowedFields: DNeuralUltrasoundVoiceFieldId.allCases,
                localization: VoiceLocalizationTestSupport.dictation(
                    locale: locale,
                ),
            ),
        ).process(
            generated: DNeuralUltrasoundProposalGenerationResponse(
                proposals: [DNeuralUltrasoundProposalGenerationItem(
                    fieldId: .examinationDescription,
                    value: "Эхогенная взвесь.",
                    sourceQuote: "эхагенная взвесь",
                    accuracy: .full,
                )],
            ),
            source: .serverModel,
        )
        let transcript = DSpeechTranscript(
            rawText: raw,
            correctedText: raw,
            locale: locale,
            engine: .whisperKit,
            completion: .finished,
        )
        let plan = ScanSpeechConfidencePolicy.plan(
            proposal: proposal,
            transcript: transcript,
            parsedText: raw,
            noComplaintsPattern: VoiceLocalizationTestSupport.dictation(
                locale: locale,
            ).pattern(
                key: .noComplaintsValue,
            ),
        )
        #expect(
            plan.automatic.isEmpty,
        )
        let field = try #require(
            plan.uncertain.first,
        )
        #expect(
            field.value == .text(
                "Эхогенная взвесь.",
            ),
        )
        #expect(
            field.sourceQuote == "эхагенная взвесь",
        )
        #expect(
            field.accuracy == .questionable,
        )
        #expect(
            field.warnings.contains(
                .textChanged,
            ),
        )
    }

    @Test(
        "Repeat stability cannot certify medical prose, while clear scalar fields still apply",
    )
    func medicalProseNeedsReview() {
        let raw = "Жалобы: Боль в колене. Спокой боли нет. Пол мужчина."
        let transcript = DSpeechTranscript(
            rawText: raw,
            correctedText: raw,
            locale: Locale(
                identifier: "ru",
            ),
            engine: .whisperKit,
            completion: .finished,
            decodingSpans: [.init(
                utf16Start: 0,
                utf16Length: (raw as NSString).length,
                averageLogProbability: -0.01,
                temperature: 0,
                compressionRatio: 1.2,
                recheckedText: raw,
            )],
        )
        let proposal = DNeuralUltrasoundDictationProposal(
            source: .serverModel,
            proposals: [
                .init(
                    id: .patientComplaints,
                    value: .text(
                        "Боль в колене. Спокой боли нет.",
                    ),
                    sourceQuote: "Жалобы: Боль в колене. Спокой боли нет.",
                ),
                .init(
                    id: .patientGender,
                    value: .gender(
                        .male,
                    ),
                    sourceQuote: "Пол мужчина.",
                ),
            ],
        )
        let plan = ScanSpeechConfidencePolicy.plan(
            proposal: proposal,
            transcript: transcript,
            parsedText: raw,
            noComplaintsPattern: VoiceLocalizationTestSupport.dictation(
                locale: transcript.locale,
            ).pattern(
                key: .noComplaintsValue,
            ),
        )
        #expect(
            plan.automatic.map(
                \.id,
            ) == [.patientGender],
        )
        #expect(
            plan.uncertain.map(
                \.id,
            ) == [.patientComplaints],
        )
    }

    @Test(
        "Whisper requires complete stable decoder evidence and keeps proper names for review",
    )
    func whisperEvidence() throws {
        let raw = "Patient: Nathan Cole. Weight: 81.3 kg. Gender male."
        let proposal = DNeuralUltrasoundDictationProposal(
            source: .localModel,
            proposals: [
                DNeuralUltrasoundVoiceFieldProposal(
                    id: .patientName,
                    value: .text(
                        "Nathan Cole",
                    ),
                    sourceQuote: "Patient: Nathan Cole.",
                ),
                DNeuralUltrasoundVoiceFieldProposal(
                    id: .patientWeightKG,
                    value: .number(
                        81.3,
                    ),
                    sourceQuote: "Weight: 81.3 kg.",
                ),
                DNeuralUltrasoundVoiceFieldProposal(
                    id: .patientGender,
                    value: .gender(
                        .male,
                    ),
                    sourceQuote: "male",
                ),
            ],
        )

        func transcript(
            score: Double,
            repeated: String?,
        ) -> DSpeechTranscript {
            DSpeechTranscript(
                rawText: raw,
                correctedText: raw,
                locale: Locale(
                    identifier: "en",
                ),
                engine: .whisperKit,
                completion: .finished,
                decodingSpans: [DSpeechDecodingSpan(
                    utf16Start: 0,
                    utf16Length: (raw as NSString).length,
                    averageLogProbability: score,
                    temperature: 0,
                    compressionRatio: 1.2,
                    recheckedText: repeated,
                )],
            )
        }

        let strong = ScanSpeechConfidencePolicy.plan(
            proposal: proposal,
            transcript: transcript(
                score: -0.2,
                repeated: raw,
            ),
            parsedText: raw,
            noComplaintsPattern: VoiceLocalizationTestSupport.dictation(
                locale: transcript(
                    score: -0.2,
                    repeated: raw,
                ).locale,
            ).pattern(
                key: .noComplaintsValue,
            ),
        )
        #expect(
            strong.automatic.map(
                \.id,
            ) == [.patientWeightKG, .patientGender],
        )
        #expect(
            strong.uncertain.map(
                \.id,
            ) == [.patientName],
        )
        let weak = ScanSpeechConfidencePolicy.plan(
            proposal: proposal,
            transcript: transcript(
                score: -0.31,
                repeated: raw,
            ),
            parsedText: raw,
            noComplaintsPattern: VoiceLocalizationTestSupport.dictation(
                locale: transcript(
                    score: -0.31,
                    repeated: raw,
                ).locale,
            ).pattern(
                key: .noComplaintsValue,
            ),
        )
        #expect(
            weak.automatic.isEmpty,
        )
        let missing = ScanSpeechConfidencePolicy.plan(
            proposal: proposal,
            transcript: transcript(
                score: -0.2,
                repeated: nil,
            ),
            parsedText: raw,
            noComplaintsPattern: VoiceLocalizationTestSupport.dictation(
                locale: transcript(
                    score: -0.2,
                    repeated: nil,
                ).locale,
            ).pattern(
                key: .noComplaintsValue,
            ),
        )
        #expect(
            missing.automatic.isEmpty,
        )
        let changed = ScanSpeechConfidencePolicy.plan(
            proposal: proposal,
            transcript: transcript(
                score: -0.2,
                repeated: raw.replacingOccurrences(
                    of: "male",
                    with: "female",
                ),
            ),
            parsedText: raw,
            noComplaintsPattern: VoiceLocalizationTestSupport.dictation(
                locale: transcript(
                    score: -0.2,
                    repeated: raw.replacingOccurrences(
                        of: "male",
                        with: "female",
                    ),
                ).locale,
            ).pattern(
                key: .noComplaintsValue,
            ),
        )
        #expect(
            changed.automatic.map(
                \.id,
            ) == [.patientWeightKG],
        )
    }

    @Test(
        "Only literal structured fields with strong recognition evidence bypass review",
    )
    func automaticFields() throws {
        let proposal = try parsed(
            text: text,
        )
        let transcript = recording(
            rawText: text,
            confidence: 1,
        )
        let plan = ScanSpeechConfidencePolicy.plan(
            proposal: proposal,
            transcript: transcript,
            parsedText: text,
            noComplaintsPattern: VoiceLocalizationTestSupport.dictation(
                locale: transcript.locale,
            ).pattern(
                key: .noComplaintsValue,
            ),
        )

        #expect(
            Set(
                plan.automatic.map(
                    \.id,
                ),
            ) == Set(
                [
                    .examinationNumber,
                    .patientGender,
                    .patientWeightKG,
                ],
            ),
        )
        #expect(
            plan.uncertain.contains {
                $0.id == .patientDateOfBirth
            },
        )
        #expect(
            plan.uncertain.contains {
                $0.id == .patientComplaints
            },
        )
    }

    @Test(
        "Missing or weak confidence keeps every field for review",
    )
    func weakRecognition() throws {
        let proposal = try parsed(
            text: text,
        )
        for confidence in [0.69, nil] as [Double?] {
            let plan = ScanSpeechConfidencePolicy.plan(
                proposal: proposal,
                transcript: recording(
                    rawText: text,
                    confidence: confidence,
                ),
                parsedText: text,
                noComplaintsPattern: VoiceLocalizationTestSupport.dictation(
                    locale: recording(
                        rawText: text,
                        confidence: confidence,
                    ).locale,
                ).pattern(
                    key: .noComplaintsValue,
                ),
            )
            #expect(
                plan.automatic.isEmpty,
            )
        }
    }

    @Test(
        "A clear identifier can be filled when its label has low confidence",
    )
    func identifierUsesValueEvidence() throws {
        let proposal = try parsed(
            text: text,
        )
        let value = "123"
        let range = try #require(
            text.range(
                of: value,
            ),
        )
        let start = NSRange(
            text.startIndex ..< range.lowerBound,
            in: text,
        ).length
        let valueLength = (value as NSString).length
        let totalLength = (text as NSString).length
        let transcript = DSpeechTranscript(
            rawText: text,
            correctedText: text,
            locale: Locale(
                identifier: "ru_RU",
            ),
            engine: .speechAnalyzer,
            completion: .finished,
            confidenceSpans: [
                DSpeechConfidenceSpan(
                    utf16Start: 0,
                    utf16Length: start,
                    confidence: 0.3,
                ),
                DSpeechConfidenceSpan(
                    utf16Start: start,
                    utf16Length: valueLength,
                    confidence: 0.9,
                ),
                DSpeechConfidenceSpan(
                    utf16Start: start + valueLength,
                    utf16Length: totalLength - start - valueLength,
                    confidence: 0.3,
                ),
            ],
        )
        let plan = ScanSpeechConfidencePolicy.plan(
            proposal: proposal,
            transcript: transcript,
            parsedText: text,
            noComplaintsPattern: VoiceLocalizationTestSupport.dictation(
                locale: transcript.locale,
            ).pattern(
                key: .noComplaintsValue,
            ),
        )
        #expect(
            plan.automatic.map(
                \.id,
            ) == [.examinationNumber],
        )
    }

    @Test(
        "A number embedded in another number is not identifier evidence",
    )
    func identifierRequiresBoundaries() {
        let raw = "номер исследования: 123"
        let proposal = DNeuralUltrasoundDictationProposal(
            source: .labeledDictation,
            proposals: [DNeuralUltrasoundVoiceFieldProposal(
                id: .examinationNumber,
                value: .text(
                    "23",
                ),
                sourceQuote: raw,
            )],
        )
        let plan = ScanSpeechConfidencePolicy.plan(
            proposal: proposal,
            transcript: recording(
                rawText: raw,
                confidence: 1,
            ),
            parsedText: raw,
            noComplaintsPattern: VoiceLocalizationTestSupport.dictation(
                locale: recording(
                    rawText: raw,
                    confidence: 1,
                ).locale,
            ).pattern(
                key: .noComplaintsValue,
            ),
        )
        #expect(
            plan.automatic.isEmpty,
        )
    }

    @Test(
        "Model output and validation warnings always require review",
    )
    func unverifiedProposal() throws {
        let labeled = try parsed(
            text: text,
        )
        let model = DNeuralUltrasoundDictationProposal(
            source: .localModel,
            proposals: labeled.proposals,
        )
        let modelPlan = ScanSpeechConfidencePolicy.plan(
            proposal: model,
            transcript: recording(
                rawText: text,
                confidence: 1,
            ),
            parsedText: text,
            noComplaintsPattern: VoiceLocalizationTestSupport.dictation(
                locale: recording(
                    rawText: text,
                    confidence: 1,
                ).locale,
            ).pattern(
                key: .noComplaintsValue,
            ),
        )
        #expect(
            modelPlan.automatic.isEmpty,
        )

        let first = try #require(
            labeled.proposals.first,
        )
        let warned = DNeuralUltrasoundDictationProposal(
            source: .labeledDictation,
            proposals: [DNeuralUltrasoundVoiceFieldProposal(
                id: first.id,
                value: first.value,
                sourceQuote: first.sourceQuote,
                warnings: [.ambiguousDictation],
            )],
        )
        let warnedPlan = ScanSpeechConfidencePolicy.plan(
            proposal: warned,
            transcript: recording(
                rawText: text,
                confidence: 1,
            ),
            parsedText: text,
            noComplaintsPattern: VoiceLocalizationTestSupport.dictation(
                locale: recording(
                    rawText: text,
                    confidence: 1,
                ).locale,
            ).pattern(
                key: .noComplaintsValue,
            ),
        )
        #expect(
            warnedPlan.automatic.isEmpty,
        )
    }

    @Test(
        "A questionable field always requires review even with strong speech evidence",
    )
    func questionableAccuracyRequiresReview() {
        let raw = "номер исследования: 123"
        let proposal = DNeuralUltrasoundDictationProposal(
            source: .labeledDictation,
            proposals: [DNeuralUltrasoundVoiceFieldProposal(
                id: .examinationNumber,
                value: .text(
                    "123",
                ),
                sourceQuote: raw,
                accuracy: .questionable,
            )],
        )
        let plan = ScanSpeechConfidencePolicy.plan(
            proposal: proposal,
            transcript: recording(
                rawText: raw,
                confidence: 1,
            ),
            parsedText: raw,
            noComplaintsPattern: VoiceLocalizationTestSupport.dictation(
                locale: recording(
                    rawText: raw,
                    confidence: 1,
                ).locale,
            ).pattern(
                key: .noComplaintsValue,
            ),
        )
        #expect(
            plan.automatic.isEmpty,
        )
        #expect(
            plan.uncertain.map(
                \.id,
            ) == [.examinationNumber],
        )
    }

    @Test(
        "A mixed proposal retains automatic eligibility only for its labeled fields",
    )
    func mixedFieldSources() throws {
        let labeled = try parsed(
            text: text,
        )
        let mixed = DNeuralUltrasoundDictationProposal(
            source: .localModel,
            proposals: labeled.proposals,
            fieldSources: [
                .examinationNumber: .labeledDictation,
                .patientGender: .localModel,
                .patientWeightKG: .explicitFacts,
            ],
        )
        let plan = ScanSpeechConfidencePolicy.plan(
            proposal: mixed,
            transcript: recording(
                rawText: text,
                confidence: 1,
            ),
            parsedText: text,
            noComplaintsPattern: VoiceLocalizationTestSupport.dictation(
                locale: recording(
                    rawText: text,
                    confidence: 1,
                ).locale,
            ).pattern(
                key: .noComplaintsValue,
            ),
        )
        #expect(
            plan.automatic.map(
                \.id,
            ) == [.examinationNumber],
        )
        #expect(
            plan.uncertain.contains {
                $0.id == .patientGender
            },
        )
        #expect(
            plan.uncertain.contains {
                $0.id == .patientWeightKG
            },
        )
    }

    @Test(
        "Editing and lexicon changes require review, while completed fields survive interruption",
    )
    func changedSource() throws {
        let proposal = try parsed(
            text: text,
        )
        let edited = ScanSpeechConfidencePolicy.plan(
            proposal: proposal,
            transcript: recording(
                rawText: text,
                confidence: 1,
            ),
            parsedText: text + " исправлено",
            noComplaintsPattern: VoiceLocalizationTestSupport.dictation(
                locale: recording(
                    rawText: text,
                    confidence: 1,
                ).locale,
            ).pattern(
                key: .noComplaintsValue,
            ),
        )
        #expect(
            edited.automatic.isEmpty,
        )

        let incomplete = ScanSpeechConfidencePolicy.plan(
            proposal: proposal,
            transcript: recording(
                rawText: text,
                confidence: 1,
                completion: .timedOut,
            ),
            parsedText: text,
            noComplaintsPattern: VoiceLocalizationTestSupport.dictation(
                locale: recording(
                    rawText: text,
                    confidence: 1,
                    completion: .timedOut,
                ).locale,
            ).pattern(
                key: .noComplaintsValue,
            ),
        )
        #expect(
            incomplete.automatic.map(
                \.id,
            ) == [.examinationNumber, .patientGender, .patientWeightKG],
        )

        let changed = ScanSpeechConfidencePolicy.plan(
            proposal: proposal,
            transcript: recording(
                rawText: text.replacingOccurrences(
                    of: "мужчина",
                    with: "женщина",
                ),
                correctedText: text,
                confidence: 1,
            ),
            parsedText: text,
            noComplaintsPattern: VoiceLocalizationTestSupport.dictation(
                locale: recording(
                    rawText: text.replacingOccurrences(
                        of: "мужчина",
                        with: "женщина",
                    ),
                    correctedText: text,
                    confidence: 1,
                ).locale,
            ).pattern(
                key: .noComplaintsValue,
            ),
        )
        #expect(
            changed.automatic.allSatisfy {
                $0.id != .patientGender
            },
        )
    }

    @Test
    func interruptedTrailingFieldNeedsReview() throws {
        let partialText = "пол: мужчина; вес: 72 кг"
        let proposal = try parsed(
            text: partialText,
        )
        for completion: DSpeechCompletion in [.timedOut, .interrupted, .failed] {
            let transcript = recording(
                rawText: partialText,
                confidence: 1,
                completion: completion,
            )
            let plan = ScanSpeechConfidencePolicy.plan(
                proposal: proposal,
                transcript: transcript,
                parsedText: partialText,
                noComplaintsPattern: VoiceLocalizationTestSupport.dictation(
                    locale: transcript.locale,
                ).pattern(
                    key: .noComplaintsValue,
                ),
            )
            #expect(
                plan.automatic.map(
                    \.id,
                ) == [.patientGender],
            )
            #expect(
                plan.uncertain.contains {
                    $0.id == .patientWeightKG
                },
            )
        }
    }

    @Test(
        "A quote must be unique and covered across its entire UTF-16 range",
    )
    func quoteCoverage() {
        let quote = "пол: мужчина"
        let raw = "😀 пол: мужчина"
        let offset = ("😀 " as NSString).length
        let full = DSpeechConfidenceSpan(
            utf16Start: offset,
            utf16Length: (quote as NSString).length,
            confidence: 0.995,
        )
        #expect(
            ScanSpeechConfidencePolicy.minimumConfidence(
                for: quote,
                in: raw,
                spans: [full],
            ) == 0.995,
        )
        let short = DSpeechConfidenceSpan(
            utf16Start: offset,
            utf16Length: 3,
            confidence: 1,
        )
        #expect(
            ScanSpeechConfidencePolicy.minimumConfidence(
                for: quote,
                in: raw,
                spans: [short],
            ) == nil,
        )
        #expect(
            ScanSpeechConfidencePolicy.minimumConfidence(
                for: quote,
                in: "\(raw); \(quote)",
                spans: [full],
            ) == nil,
        )
    }

    @Test
    func toneProposalsRequireReviewWithoutCalibratedAudioEvidence() throws {
        let proposal = try parsed(
            text: text,
        )
        let transcript = DSpeechTranscript(
            rawText: text,
            correctedText: text,
            locale: Locale(
                identifier: "ru",
            ),
            engine: .tOne,
            completion: .finished,
        )
        let plan = ScanSpeechConfidencePolicy.plan(
            proposal: proposal,
            transcript: transcript,
            parsedText: text,
            noComplaintsPattern: VoiceLocalizationTestSupport.dictation(
                locale: Locale(
                    identifier: "ru",
                ),
            ).pattern(
                key: .noComplaintsValue,
            ),
        )
        #expect(
            !proposal.proposals.isEmpty,
        )
        #expect(
            plan.automatic.isEmpty,
        )
        #expect(
            plan.uncertain.count == proposal.proposals.count,
        )
    }

    private func parsed(
        text: String,
    ) throws -> DNeuralUltrasoundDictationProposal {
        try #require(
            DNeuralUltrasoundDictationLabeledFormParser.parse(
                request: DNeuralUltrasoundDictationParseRequest(
                    text: text,
                    examinationTypeId: "abdominalCavity",
                    examinationTypeTitle: "Unit-test examination",
                    locale: Locale(
                        identifier: "ru_RU",
                    ),
                    allowedFields: DNeuralUltrasoundVoiceFieldId.allCases,
                    localization: VoiceLocalizationTestSupport.dictation(
                        locale: Locale(
                            identifier: "ru_RU",
                        ),
                    ),
                ),
            ),
        )
    }

    private func recording(
        rawText: String,
        correctedText: String? = nil,
        confidence: Double?,
        completion: DSpeechCompletion = .finished,
    ) -> DSpeechTranscript {
        let spans = confidence.map {
            [DSpeechConfidenceSpan(
                utf16Start: 0,
                utf16Length: (rawText as NSString).length,
                confidence: $0,
            )]
        } ?? []
        return DSpeechTranscript(
            rawText: rawText,
            correctedText: correctedText ?? rawText,
            locale: Locale(
                identifier: "ru_RU",
            ),
            engine: .speechAnalyzer,
            completion: completion,
            confidenceSpans: spans,
        )
    }
}
