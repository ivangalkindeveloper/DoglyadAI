import Foundation

enum DNeuralUltrasoundDictationExplicitFactsExtractor {
    private struct DNeuralUltrasoundFactMatch {
        let quote: String
        let value: String

        init(
            quote: String,
            value: String,
        ) {
            self.quote = quote
            self.value = value
        }
    }

    static func extract(
        request: DNeuralUltrasoundDictationParseRequest,
    ) -> [DNeuralUltrasoundVoiceFieldProposal] {
        let localization = request.localization
        let text = request.text
        let locale = request.locale
        var fields: [DNeuralUltrasoundVoiceFieldProposal] = []
        if let readiness = DNeuralUltrasoundPatientReadiness.parse(
            text: text,
            localization: localization,
        ) {
            append(
                id: .isPatientPreparedForExamination,
                value: .boolean(
                    readiness.isPrepared,
                ),
                quote: readiness.quote,
                to: &fields,
                request: request,
            )
        }
        let digit = localization.pattern(
            key: .identifierDigit,
        )
        let literalIdentifier = #"(?:[\p{L}]{1,8}[0-9]+|[\p{L}\p{N}]+(?:[-_/][\p{L}\p{N}]+)+)"#
        let identifierPattern = #"(?<![\p{L}\p{N}])"# + DNeuralUltrasoundDictationIdentifierCue.pattern(
            localization: localization,
        ) + localization.pattern(
            key: .identifierValuePrefix,
        ) + #"("#
            + literalIdentifier + #"|"# + digit + #"(?:(?:\s*,\s*|\s+)"# + digit + #"){0,7})"# + localization.pattern(
                key: .identifierValueSuffix,
            )
        if let match = uniqueMatch(
            pattern: identifierPattern,
            in: text,
        ),
            let identifier = identifier(
                text: match.value,
                locale: locale,
                localization: localization,
            ),
            let range = text.range(
                of: match.quote,
            )
        {
            let nextWord = DNeuralUltrasoundDictationTextFacts.matches(
                pattern: #"^\s*([\p{L}]+)"#,
                in: String(
                    text[
                        range.upperBound...,
                    ],
                ),
            ).first?
                .trimmingCharacters(
                    in: .whitespacesAndNewlines,
                ).lowercased(
                    with: locale,
                )
            if nextWord.flatMap(
                {
                    DNeuralDictationUnit.fromWord(
                        word: $0,
                        localization: localization,
                    )
                },
            ) == nil {
                append(
                    id: .examinationNumber,
                    value: .text(
                        identifier,
                    ),
                    quote: match.quote,
                    to: &fields,
                    request: request,
                )
            }
        }

        let namePatterns = localization.namePatterns
        if let match = firstUniqueMatch(
            patterns: namePatterns,
            in: text,
        ), ![DNeuralUltrasoundDictationLocalizationKey.patientPreparedEvidence, .patientUnpreparedEvidence].contains(
            where: {
                localization.matches(
                    key: $0,
                    text: match.quote,
                )
            },
        ) {
            append(
                id: .patientName,
                value: .text(
                    match.value,
                ),
                quote: match.quote,
                to: &fields,
                request: request,
            )
        }

        let genderPatterns = localization.genderPatterns
        if let match = firstUniqueMatch(
            patterns: genderPatterns,
            in: text,
        ) {
            guard let gender = DNeuralVoiceGender.fromSpokenWord(
                text: match.value,
                localization: localization,
            ) else {
                return fields
            }
            append(
                id: .patientGender,
                value: .gender(
                    gender,
                ),
                quote: match.quote,
                to: &fields,
                request: request,
            )
        }

        let datePattern = localization.pattern(
            key: .birthDateFact,
        )
        let compactDate = uniqueMatch(
            pattern: localization.pattern(
                key: .compactBirthFact,
            ),
            in: text,
        )
        let isoBirthPattern = localization.pattern(
            key: .isoBirthFact,
        )
        let namedBirthPattern = localization.pattern(
            key: .namedBirthFact,
        )
        if let match = compactDate ?? uniqueMatch(
            pattern: isoBirthPattern,
            in: text,
        )
            ?? uniqueMatch(
                pattern: namedBirthPattern,
                in: text,
            )
            ?? uniqueMatch(
                pattern: datePattern,
                in: text,
            )
        {
            let quote = localization.isBirthEvidenceValueUsed ? match.value : match.quote
            if let date = date(
                text: match.value,
                quote: quote,
                locale: locale,
                localization: localization,
            ) {
                append(
                    id: .patientDateOfBirth,
                    value: .date(
                        date,
                    ),
                    quote: quote,
                    to: &fields,
                    request: request,
                )
            }
        }

        let cardinal = #"([0-9]+(?:[.,][0-9]+)?|[\p{L}\p{N}-]+(?:\s+[\p{L}\p{N}-]+){0,3})"#
        let heightPattern = localization.pattern(
            key: .heightFactCue,
        ) + cardinal
            + localization.pattern(
                key: .heightFactUnits,
            )
        let tallPattern = localization.pattern(
            key: .tallFactCue,
        ) + cardinal + localization.pattern(
            key: .tallFactUnits,
        )
        if let match = uniqueMatch(
            pattern: heightPattern,
            in: text,
        ) ?? uniqueMatch(
            pattern: tallPattern,
            in: text,
        ),
            let number = number(
                text: match.value,
                locale: locale,
                localization: localization,
            )
        {
            append(
                id: .patientHeightCM,
                value: .number(
                    number,
                ),
                quote: match.quote,
                to: &fields,
                request: request,
            )
        }

        let weightPattern = localization.pattern(
            key: .weightFactCue,
        ) + cardinal
            + localization.pattern(
                key: .weightFactUnits,
            )
        let inWeightPattern = localization.pattern(
            key: .inWeightFact,
        )
        if let match = uniqueMatch(
            pattern: weightPattern,
            in: text,
        ) ?? uniqueMatch(
            pattern: inWeightPattern,
            in: text,
        ),
            let number = number(
                text: match.value,
                locale: locale,
                localization: localization,
            )
        {
            append(
                id: .patientWeightKG,
                value: .number(
                    number,
                ),
                quote: match.quote,
                to: &fields,
                request: request,
            )
        }

        let observationCue = DNeuralUltrasoundDictationObservationCue.pattern(
            localization: localization,
        )
        let complaintCue = DNeuralUltrasoundDictationSectionCue.complaint(
            localization: localization,
        )
        let measurementCue = DNeuralUltrasoundDictationSectionCue.measurement(
            localization: localization,
        )
        let recordCue = DNeuralUltrasoundDictationFollowingFieldCue.recordPattern(
            localization: localization,
        )
        let complaintPattern = complaintCue + #"\s*[:,—-]?\s+(.+?)(?=\s*(?:"#
            + observationCue + #"|"# + localization.pattern(
                key: .complaintObservationBoundary,
            ) + #"|"# + measurementCue + #"|"# + recordCue + #"|"#
            + DNeuralUltrasoundDictationFollowingFieldCue.patientPattern(
                localization: localization,
            ) + #"|$))"#
        if let match = uniqueMatch(
            pattern: complaintPattern,
            in: text,
        ) {
            let complaint = match.value.trimmingCharacters(
                in: .whitespacesAndNewlines.union(
                    CharacterSet(
                        charactersIn: ".,;",
                    ),
                ),
            )

            let isMissingBoundary = complaint.range(
                of: localization.pattern(
                    key: .missingComplaintBoundary,
                ),
                options: .regularExpression,
            ) != nil
            let isExplicitEndPresent = text.range(
                of: observationCue,
                options: [.regularExpression, .caseInsensitive],
            ) != nil
            if !complaint.isEmpty, !isMissingBoundary,
               isExplicitEndPresent || complaint.split(
                   whereSeparator: \.isWhitespace,
               ).count <= 12
            {
                append(
                    id: .patientComplaints,
                    value: .text(
                        complaint,
                    ),
                    quote: match.quote,
                    to: &fields,
                    request: request,
                )
            }
        }
        if !fields.contains(
            where: \.id.isPatientComplaints,
        ),
            let absence = uniqueMatch(
                pattern: localization.pattern(
                    key: .absentComplaintFact,
                ),
                in: text,
            )
        {
            append(
                id: .patientComplaints,
                value: .text(
                    absence.value,
                ),
                quote: absence.value,
                to: &fields,
                request: request,
            )
        }

        let observationPattern = observationCue + #"\s*[,.:]?\s*(.+?)(?=\s*(?:"# + localization.pattern(
            key: .observationValueBoundary,
        ) + #"|"#
            + complaintCue + #"|"# + measurementCue + #"|"# + recordCue + #"|"#
            + DNeuralUltrasoundDictationFollowingFieldCue.patientPattern(
                localization: localization,
            ) + #"|$))"#
        if let match = uniqueMatch(
            pattern: observationPattern,
            in: text,
        ) {
            let observed = match.value.trimmingCharacters(
                in: .whitespacesAndNewlines,
            )
            if !observed.isEmpty {
                append(
                    id: .examinationDescription,
                    value: .text(
                        DNeuralUltrasoundDictationDescriptionNormalizer.normalize(
                            text: observed,
                            locale: locale,
                            localization: localization,
                        ),
                    ),
                    quote: match.quote,
                    to: &fields,
                    request: request,
                )
            }
        }
        return fields
    }

    private static func append(
        id: DNeuralUltrasoundVoiceFieldId,
        value: DNeuralVoiceFieldValue,
        quote: String,
        to fields: inout [DNeuralUltrasoundVoiceFieldProposal],
        request: DNeuralUltrasoundDictationParseRequest,
    ) {
        guard request.allowedFields.contains(
            id,
        ) else {
            return
        }
        let warnings = DNeuralUltrasoundDictationProposalValidator.warnings(
            fieldId: id,
            value: value,
            sourceQuote: quote,
            request: request,
        )
        switch id {
        case .examinationNumber:
            guard !warnings.contains(
                .identifierMismatch,
            ) else {
                return
            }
        case .patientGender:
            guard !warnings.contains(
                .genderUnverified,
            ) else {
                return
            }
        case .patientName, .patientDateOfBirth, .patientHeightCM,
             .patientWeightKG, .patientComplaints, .examinationDescription, .isPatientPreparedForExamination:
            break
        }
        fields.append(
            DNeuralUltrasoundVoiceFieldProposal(
                id: id,
                value: value,
                sourceQuote: quote,
                warnings: warnings,
            ),
        )
    }

    private static func identifier(
        text: String,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ) -> String? {
        let trimmed = text.trimmingCharacters(
            in: .whitespacesAndNewlines,
        )
        if trimmed.range(
            of: #"^[0-9]+$"#,
            options: .regularExpression,
        ) != nil {
            return trimmed
        }
        if trimmed.contains(
            where: \.isNumber,
        ),
            trimmed.range(
                of: #"^[\p{L}\p{N}]+(?:[-_/][\p{L}\p{N}]+)*$"#,
                options: .regularExpression,
            ) != nil
        {
            return trimmed
        }

        if trimmed.range(
            of: #"^[0-9]+(?:\s*,\s*[0-9]+){1,2}$"#,
            options: .regularExpression,
        ) != nil {
            let digits = String(
                trimmed.filter(
                    \.isNumber,
                ),
            )
            if digits.count <= 4 {
                return digits
            }
        }
        return DNeuralSpokenDigitSequence.parse(
            text: trimmed,
            locale: locale,
            localization: localization.numbers,
        )
    }

    private static func number(
        text: String,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ) -> Double? {
        if let parsed = Double(
            text.replacingOccurrences(
                of: ",",
                with: ".",
            ),
        ), parsed.isFinite, parsed > 0 {
            return parsed
        }
        return DNeuralSpokenCardinal.parse(
            text: text,
            locale: locale,
            localization: localization.numbers,
        ).map(
            Double.init,
        )
    }

    private static func date(
        text: String,
        quote: String,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ) -> Date? {
        if let spoken = DNeuralUltrasoundDictationSpokenBirthDate.parse(
            quote: quote,
            locale: locale,
            localization: localization,
        ) {
            return spoken
        }
        let literal = text.replacingOccurrences(
            of: localization.pattern(
                key: .birthDateTrailingCue,
            ),
            with: "",
            options: .regularExpression,
        ).trimmingCharacters(
            in: .whitespacesAndNewlines,
        )
        let isoDate: String = if literal.range(
            of: #"^(?:19|20)\d{6}$"#,
            options: .regularExpression,
        ) != nil {
            "\(literal.prefix(4))-\(literal.dropFirst(4).prefix(2))-\(literal.suffix(2))"
        } else {
            literal
        }
        guard let parsed = try? DNeuralVoiceFieldValue.parse(
            fieldId: .patientDateOfBirth,
            text: isoDate,
            locale: locale,
            localization: localization,
        ),
            case let .date(
                date,
            ) = parsed
        else {
            return nil
        }
        return date
    }

    private static func uniqueMatch(
        pattern: String,
        in text: String,
    ) -> DNeuralUltrasoundFactMatch? {
        guard let expression = try? NSRegularExpression(
            pattern: pattern,
            options: [.caseInsensitive, .dotMatchesLineSeparators],
        )
        else {
            return nil
        }
        let matches = expression.matches(
            in: text,
            range: NSRange(
                text.startIndex ..< text.endIndex,
                in: text,
            ),
        )
        guard matches.count == 1, let match = matches.first,
              let quoteRange = Range(
                  match.range,
                  in: text,
              ),
              let valueRange = Range(
                  match.range(
                      at: 1,
                  ),
                  in: text,
              )
        else {
            return nil
        }
        return DNeuralUltrasoundFactMatch(
            quote: String(
                text[
                    quoteRange,
                ],
            ),
            value: String(
                text[
                    valueRange,
                ],
            ),
        )
    }

    private static func firstUniqueMatch(
        patterns: [String],
        in text: String,
    ) -> DNeuralUltrasoundFactMatch? {
        for pattern in patterns {
            if let match = uniqueMatch(
                pattern: pattern,
                in: text,
            ) {
                return match
            }
        }
        return nil
    }
}
