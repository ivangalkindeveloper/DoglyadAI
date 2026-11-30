import Foundation

struct DNeuralUltrasoundProposalProcessor {
    private let request: DNeuralUltrasoundDictationParseRequest
    private let labeled: DNeuralUltrasoundDictationProposal?
    private let explicit: [DNeuralUltrasoundVoiceFieldProposal]

    init(
        request: DNeuralUltrasoundDictationParseRequest,
    ) {
        self.request = request
        labeled = DNeuralUltrasoundDictationLabeledFormParser.parse(
            request: request,
        )
        explicit = DNeuralUltrasoundDictationExplicitFactsExtractor.extract(
            request: request,
        )
    }

    var deterministic: DNeuralUltrasoundDictationProposal {
        reconcile(
            generated: nil,
        )
    }

    func process(
        generated: DNeuralUltrasoundProposalGenerationResponse,
        source: DNeuralDictationProposalSource,
    ) throws -> DNeuralUltrasoundDictationProposal {
        try reconcile(
            generated: Self.validate(
                generated: generated,
                request: request,
                source: source,
            ),
        )
    }

    private func reconcile(
        generated: DNeuralUltrasoundDictationProposal?,
    ) -> DNeuralUltrasoundDictationProposal {
        DNeuralUltrasoundDictationProposalReconciler.reconcile(
            request: request,
            labeled: labeled,
            explicit: explicit,
            generated: generated,
        )
    }

    static func validate(
        generated: DNeuralUltrasoundProposalGenerationResponse,
        request: DNeuralUltrasoundDictationParseRequest,
        source: DNeuralDictationProposalSource = .localModel,
    ) throws -> DNeuralUltrasoundDictationProposal {
        let localization = request.localization
        var seen = Set<DNeuralUltrasoundVoiceFieldId>()
        var verified: [DNeuralUltrasoundVoiceFieldProposal] = []

        for item in generated.proposals {
            guard request.allowedFields.contains(
                item.fieldId,
            ) else {
                throw DNeuralUltrasoundDictationProposalError.fieldNotAllowed(
                    item.fieldId,
                )
            }
            guard seen.insert(
                item.fieldId,
            ).inserted else {
                throw DNeuralUltrasoundDictationProposalError.duplicateField(
                    item.fieldId,
                )
            }
            guard let sourceQuote = Self.verbatimQuote(
                proposed: item.sourceQuote,
                in: request.text,
                locale: request.locale,
            ) else {
                continue
            }
            let value: DNeuralVoiceFieldValue
            let isDateCorrected: Bool
            do {
                let generatedValue = try DNeuralVoiceFieldValue.parse(
                    fieldId: item.fieldId,
                    text: Self.normalizedValue(
                        value: item.value,
                        for: item.fieldId,
                        locale: request.locale,
                        localization: localization,
                    ),
                    locale: request.locale,
                    localization: localization,
                )
                if item.fieldId.isPatientDateOfBirth,
                   case let .date(
                       generatedDate,
                   ) = generatedValue,
                   let spokenDate = DNeuralUltrasoundDictationSpokenBirthDate.parse(
                       quote: sourceQuote,
                       locale: request.locale,
                       localization: localization,
                   )
                {
                    value = .date(
                        spokenDate,
                    )
                    isDateCorrected = spokenDate != generatedDate
                } else {
                    value = generatedValue
                    isDateCorrected = false
                }
            } catch DNeuralUltrasoundDictationProposalError.invalidValue {
                continue
            }
            var warnings = DNeuralUltrasoundDictationProposalValidator.warnings(
                fieldId: item.fieldId,
                value: value,
                sourceQuote: sourceQuote,
                request: request,
            )
            if isDateCorrected, !warnings.contains(
                .ambiguousDictation,
            ) {
                warnings.append(
                    .ambiguousDictation,
                )
            }

            if Self.lacksFieldEvidence(
                fieldId: item.fieldId,
                value: value,
                warnings: warnings,
                sourceQuote: sourceQuote,
                request: request,
            ) {
                continue
            }
            verified.append(
                DNeuralUltrasoundVoiceFieldProposal(
                    id: item.fieldId,
                    value: value,
                    sourceQuote: sourceQuote,
                    accuracy: (item.fieldId.isPatientComplaints || item.fieldId.isExaminationDescription)
                        && !warnings.isEmpty ? .questionable : item.accuracy,
                    warnings: warnings,
                ),
            )
        }

        return DNeuralUltrasoundDictationProposal(
            source: source,
            proposals: verified,
        )
    }

    private static func verbatimQuote(
        proposed: String,
        in text: String,
        locale: Locale,
    ) -> String? {
        guard !proposed.trimmingCharacters(
            in: .whitespacesAndNewlines,
        ).isEmpty else {
            return nil
        }
        if text.contains(
            proposed,
        ) {
            return proposed
        }

        var literal = proposed.trimmingCharacters(
            in: .whitespacesAndNewlines,
        )
        while let last = literal.last, ".,;:!?".contains(
            last,
        ) {
            literal.removeLast()
        }
        guard !literal.isEmpty,
              let range = text.range(
                  of: literal,
                  options: .caseInsensitive,
                  locale: locale,
              ),
              text.range(
                  of: literal,
                  options: .caseInsensitive,
                  range: range.upperBound ..< text.endIndex,
                  locale: locale,
              ) == nil
        else {
            return nil
        }
        return String(
            text[
                range,
            ],
        )
    }

    private static func normalizedValue(
        value: String,
        for fieldId: DNeuralUltrasoundVoiceFieldId,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ) -> String {
        switch fieldId {
        case .examinationNumber:
            return DNeuralSpokenDigitSequence.parse(
                text: value,
                locale: locale,
                localization: localization.numbers,
            ) ?? value
        case .examinationDescription:
            let description = DNeuralUltrasoundDictationObservationCue.removeFraming(
                from: value,
                localization: localization,
            )
            return DNeuralUltrasoundDictationNumericCorrection.apply(
                to: description,
                localization: localization,
            )
        case .patientHeightCM, .patientWeightKG:
            return DNeuralSpokenCardinal.parse(
                text: value,
                locale: locale,
                localization: localization.numbers,
            ).map {
                String(
                    $0,
                )
            } ?? value
        case .patientComplaints:
            return value.replacingOccurrences(
                of: #"^\s*(?:"# + DNeuralUltrasoundDictationSectionCue.complaint(
                    localization: localization,
                ) + #")\s*[:,—-]?\s+"#,
                with: "",
                options: [.regularExpression, .caseInsensitive],
            )
        case .patientName, .patientGender, .patientDateOfBirth, .isPatientPreparedForExamination:
            return value
        }
    }

    private static func lacksFieldEvidence(
        fieldId: DNeuralUltrasoundVoiceFieldId,
        value: DNeuralVoiceFieldValue,
        warnings: [DNeuralVoiceProposalWarning],
        sourceQuote: String,
        request: DNeuralUltrasoundDictationParseRequest,
    ) -> Bool {
        let localization = request.localization
        switch fieldId {
        case .examinationNumber:
            return warnings.contains(
                .identifierMismatch,
            )
        case .patientName:
            guard case let .text(
                name,
            ) = value else {
                return true
            }
            return warnings.contains(
                .textChanged,
            )
                || DNeuralVoiceGender.isIsolatedSpokenWord(
                    text: name,
                    localization: localization,
                )
                || !hasPatientCue(
                    before: name,
                    in: sourceQuote,
                    request: request,
                )
        case .patientGender:
            return warnings.contains(
                .genderUnverified,
            )
        case .patientDateOfBirth:
            guard warnings.contains(
                .dateUnverified,
            ) else {
                return false
            }
            return !DNeuralUltrasoundDictationTextFacts(
                text: sourceQuote,
                locale: request.locale,
                localization: localization,
            ).tokens.contains { token in
                localization.matches(
                    key: .birthEvidence,
                    text: token,
                )
            }
        case .patientHeightCM:
            return warnings.contains(
                .unitMismatch,
            )
                || !hasDirectCue(
                    in: sourceQuote,
                    request: request,
                    pattern: localization.pattern(
                        key: .directHeightCue,
                    ),
                )
        case .patientWeightKG:
            return warnings.contains(
                .unitMismatch,
            )
                || !hasDirectCue(
                    in: sourceQuote,
                    request: request,
                    pattern: localization.pattern(
                        key: .directWeightCue,
                    ),
                )
        case .examinationDescription:
            if DNeuralUltrasoundDictationProfileEvidence.containsOnlyProfile(
                quote: sourceQuote,
                locale: request.locale,
                localization: localization,
            ) {
                return true
            }
            if isPatientIdentityQuote(
                quote: sourceQuote,
                localization: localization,
            ) {
                return true
            }

            if sourceQuote.range(
                of: localization.pattern(
                    key: .absentComplaintQuote,
                ),
                options: .regularExpression,
            ) != nil {
                return true
            }

            return sourceQuote.range(
                of: #"^\s*(?:"# + DNeuralUltrasoundDictationSectionCue.complaint(
                    localization: localization,
                ) + #")"#,
                options: [.regularExpression, .caseInsensitive],
            ) != nil
                && sourceQuote.range(
                    of: DNeuralUltrasoundDictationObservationCue.pattern(
                        localization: localization,
                    ),
                    options: [.regularExpression, .caseInsensitive],
                ) == nil
                && DNeuralUltrasoundDictationTextFacts(
                    text: sourceQuote,
                    locale: request.locale,
                    localization: localization,
                ).units.isEmpty
        case .patientComplaints:
            let complaintCue = sourceQuote.range(
                of: DNeuralUltrasoundDictationSectionCue.complaint(
                    localization: localization,
                ),
                options: [.regularExpression, .caseInsensitive],
            )
            guard complaintCue == nil else {
                return false
            }
            if sourceQuote.range(
                of: #"^\s*(?:"# + DNeuralUltrasoundDictationObservationCue.pattern(
                    localization: localization,
                ) + #")"#,
                options: [.regularExpression, .caseInsensitive],
            ) != nil {
                return true
            }
            return isPatientIdentityQuote(
                quote: sourceQuote,
                localization: localization,
            )
        case .isPatientPreparedForExamination:
            guard case let .boolean(
                isPrepared,
            ) = value,
                let statement = DNeuralUltrasoundPatientReadiness.parse(
                    text: request.text,
                    localization: localization,
                ),
                let quote = DNeuralUltrasoundPatientReadiness.parse(
                    text: sourceQuote,
                    localization: localization,
                )
            else {
                return true
            }
            return statement.isPrepared != isPrepared || quote.isPrepared != isPrepared
        }
    }

    private static func isPatientIdentityQuote(
        quote: String,
        localization: DNeuralUltrasoundDictationLocalization,
    ) -> Bool {
        quote.range(
            of: localization.pattern(
                key: .patientIdentityQuote,
            ),
            options: .regularExpression,
        ) != nil
    }

    private static func hasPatientCue(
        before name: String,
        in sourceQuote: String,
        request: DNeuralUltrasoundDictationParseRequest,
    ) -> Bool {
        let localization = request.localization
        guard let quoteRange = request.text.range(
            of: sourceQuote,
        ),
            let nameRange = sourceQuote.range(
                of: name,
                options: .caseInsensitive,
                locale: request.locale,
            )
        else {
            return false
        }
        let precedingText = String(
            request.text[
                ..<quoteRange.lowerBound,
            ].suffix(
                40,
            ),
        )
        let beforeName = precedingText + String(
            sourceQuote[
                ..<nameRange.lowerBound,
            ],
        )
        let cue = localization.pattern(
            key: .patientNameCue,
        )
        return beforeName.range(
            of: cue,
            options: .regularExpression,
        ) != nil
    }

    private static func hasDirectCue(
        in quote: String,
        request: DNeuralUltrasoundDictationParseRequest,
        pattern: String,
    ) -> Bool {
        let localization = request.localization
        if quote.range(
            of: pattern,
            options: [.regularExpression, .caseInsensitive],
        ) != nil {
            return true
        }
        guard let range = request.text.range(
            of: quote,
        ),
            request.text.range(
                of: quote,
                range: range.upperBound ..< request.text.endIndex,
            ) == nil
        else {
            return false
        }

        let prefix = String(
            request.text[
                ..<range.lowerBound,
            ].suffix(
                60,
            ),
        )
        return prefix.range(
            of: pattern + localization.pattern(
                key: .directMeasurementSuffix,
            ),
            options: [.regularExpression, .caseInsensitive],
        ) != nil
    }
}
