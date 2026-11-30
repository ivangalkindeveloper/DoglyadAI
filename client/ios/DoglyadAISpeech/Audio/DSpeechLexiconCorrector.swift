import Foundation

public struct DSpeechLexiconCorrector: Sendable {
    private static let maximumDistanceRatio = 0.16
    private static let minimumMargin = 2
    private let termsByWordCount: [Int: [DSpeechLexiconTerm]]
    private let maximumWordCount: Int
    private let localization: DSpeechLexiconLocalization
    private let medicalTermCorrections: [String: String]

    public init(
        terms: [String],
        localization: DSpeechLexiconLocalization,
    ) {
        let vocabulary = Set(
            terms.flatMap {
                Self.literalWords(
                    in: $0,
                    localization: localization,
                )
            },
        )
        let medicalTermCorrections = localization.medicalTermCorrections.filter { original, replacement in
            let words = Self.literalWords(
                in: replacement,
                localization: localization,
            )
            return !words.isEmpty && words.allSatisfy {
                vocabulary.contains(
                    $0,
                )
            }
                && !original.contains(
                    where: \.isNumber,
                ) && !replacement.contains(
                    where: \.isNumber,
                )
                && Self.isNegated(
                    text: original,
                    localization: localization,
                ) == Self.isNegated(
                    text: replacement,
                    localization: localization,
                )
                && Self.sides(
                    in: original,
                    localization: localization,
                ) == Self.sides(
                    in: replacement,
                    localization: localization,
                )
                && Self.wordEndings(
                    in: original,
                    localization: localization,
                ) == Self.wordEndings(
                    in: replacement,
                    localization: localization,
                )
        }
        var grouped: [Int: [DSpeechLexiconTerm]] = [:]

        for text in terms {
            let wordCount = text.split(
                separator: " ",
            ).count
            guard wordCount > 1 else {
                continue
            }

            let normalized = Self.normalize(
                text: text,
                localization: localization,
            )
            guard !normalized.isEmpty else {
                continue
            }

            grouped[
                wordCount,
                default: [],
            ].append(
                DSpeechLexiconTerm(
                    text: text,
                    normalized: normalized,
                    wordEndings: Self.wordEndings(
                        in: text,
                        localization: localization,
                    ),
                    isNegated: Self.isNegated(
                        text: text,
                        localization: localization,
                    ),
                    sides: Self.sides(
                        in: text,
                        localization: localization,
                    ),
                ),
            )
        }

        termsByWordCount = grouped
        maximumWordCount = grouped.keys.max() ?? 0
        self.localization = localization
        self.medicalTermCorrections = medicalTermCorrections
    }

    private struct DSpeechLexiconTerm: Sendable {
        let text: String
        let normalized: [Character]
        let wordEndings: [String]
        let isNegated: Bool
        let sides: Set<DSpeechLexiconSide>

        init(
            text: String,
            normalized: [Character],
            wordEndings: [String],
            isNegated: Bool,
            sides: Set<DSpeechLexiconSide>,
        ) {
            self.text = text
            self.normalized = normalized
            self.wordEndings = wordEndings
            self.isNegated = isNegated
            self.sides = sides
        }
    }

    private enum DSpeechLexiconSide: Hashable, Sendable {
        case left
        case right
    }

    public func correct(
        text: String,
        decodingSpans: [DSpeechDecodingSpan] = [],
    ) -> String {
        let text = correctMedicalTerms(
            in: removingUnsupportedSuffix(
                from: text,
                spans: decodingSpans,
            ),
        )
        guard maximumWordCount > 1 else {
            return text
        }

        let words = text.split(
            whereSeparator: \.isWhitespace,
        )
        guard !words.isEmpty else {
            return text
        }

        var replacements = [(text: String, length: Int)?](
            repeating: nil,
            count: words.count,
        )
        var isConsumed = [Bool](
            repeating: false,
            count: words.count,
        )

        for wordCount in stride(
            from: maximumWordCount,
            through: 2,
            by: -1,
        ) {
            guard let candidates = termsByWordCount[
                wordCount,
            ] else {
                continue
            }
            guard words.count >= wordCount else {
                continue
            }

            for start in 0 ... (words.count - wordCount) {
                let range = start ..< (start + wordCount)
                guard !isConsumed[
                    range,
                ].contains(
                    true,
                ) else {
                    continue
                }

                guard !words[
                    range,
                ].dropLast().contains(
                    where: { word in
                        word.contains(
                            where: {
                                ".;:!?".contains(
                                    $0,
                                )
                            },
                        )
                    },
                ) else {
                    continue
                }
                let window = String(
                    text[
                        words[
                            start,
                        ].startIndex ..< words[
                            range.upperBound - 1,
                        ].endIndex,
                    ],
                )
                guard let match = bestMatch(
                    for: window,
                    among: candidates,
                ) else {
                    continue
                }

                replacements[
                    start,
                ] = (Self.render(
                    replacement: match,
                    preservingPunctuationOf: window,
                ), wordCount)
                for index in range {
                    isConsumed[
                        index,
                    ] = true
                }
            }
        }

        let result = NSMutableString(
            string: text,
        )
        for index in words.indices.reversed() {
            if let replacement = replacements[
                index,
            ] {
                let range = words[
                    index,
                ].startIndex ..< words[
                    index + replacement.length - 1,
                ].endIndex
                result.replaceCharacters(
                    in: NSRange(
                        range,
                        in: text,
                    ),
                    with: replacement.text,
                )
            }
        }
        return result as String
    }

    private func correctMedicalTerms(
        in text: String,
    ) -> String {
        var result = text
        for original in medicalTermCorrections.keys.sorted(
            by: {
                $0.count == $1.count ? $0 < $1 : $0.count > $1.count
            },
        ) {
            guard let replacement = medicalTermCorrections[
                original,
            ],
                let expression = try? NSRegularExpression(
                    pattern: #"(?<![\p{L}\p{N}])"# + NSRegularExpression.escapedPattern(
                        for: original,
                    ) + #"(?![\p{L}\p{N}])"#,
                    options: .caseInsensitive,
                )
            else {
                continue
            }
            let source = result as NSString
            let corrected = NSMutableString(
                string: result,
            )
            for match in expression.matches(
                in: result,
                range: NSRange(
                    location: 0,
                    length: source.length,
                ),
            ).reversed() {
                corrected.replaceCharacters(
                    in: match.range,
                    with: Self.render(
                        replacement: replacement,
                        preservingPunctuationOf: source.substring(
                            with: match.range,
                        ),
                    ),
                )
            }
            result = corrected as String
        }
        return result
    }

    private func removingUnsupportedSuffix(
        from text: String,
        spans: [DSpeechDecodingSpan],
    ) -> String {
        guard let expression = try? NSRegularExpression(
            pattern: localization.nonClinicalSuffixPattern,
            options: .caseInsensitive,
        ),
            let match = expression.firstMatch(
                in: text,
                range: NSRange(
                    text.startIndex...,
                    in: text,
                ),
            ),
            NSMaxRange(
                match.range,
            ) == (text as NSString).length
        else {
            return text
        }
        var covered = IndexSet()
        for span in spans {
            guard span.utf16Start >= 0, span.utf16Length > 0,
                  span.utf16Start <= (text as NSString).length,
                  span.utf16Length <= (text as NSString).length - span.utf16Start
            else {
                return text
            }
            let intersection = NSIntersectionRange(
                match.range,
                NSRange(
                    location: span.utf16Start,
                    length: span.utf16Length,
                ),
            )
            if intersection.length > 0 {
                guard span.isSpeechDetected == false else {
                    return text
                }
                covered.insert(
                    integersIn: intersection.location ..< NSMaxRange(
                        intersection,
                    ),
                )
            }
        }
        let source = text as NSString
        for index in match.range.location ..< NSMaxRange(
            match.range,
        ) {
            let character = source.substring(
                with: NSRange(
                    location: index,
                    length: 1,
                ),
            )
            if character.rangeOfCharacter(
                from: .alphanumerics,
            ) != nil, !covered.contains(
                index,
            ) {
                return text
            }
        }
        guard !covered.isEmpty else {
            return text
        }
        return source.substring(
            to: match.range.location,
        ).trimmingCharacters(
            in: .whitespacesAndNewlines,
        )
    }

    private func bestMatch(
        for window: String,
        among candidates: [DSpeechLexiconTerm],
    ) -> String? {
        guard !window.contains(
            where: \.isNumber,
        ) else {
            return nil
        }

        let normalized = Self.normalize(
            text: window,
            localization: localization,
        )
        guard !normalized.isEmpty else {
            return nil
        }

        let limit = Int(
            (Double(
                normalized.count,
            ) * Self.maximumDistanceRatio).rounded(),
        )
        guard limit > 0 else {
            return nil
        }

        let isNegated = Self.isNegated(
            text: window,
            localization: localization,
        )
        let sides = Self.sides(
            in: window,
            localization: localization,
        )
        let wordEndings = Self.wordEndings(
            in: window,
            localization: localization,
        )
        var best: DSpeechLexiconTerm?
        var bestDistance = Int.max
        var runnerUpDistance = Int.max

        for term in candidates {
            guard term.isNegated == isNegated, term.sides == sides else {
                continue
            }

            guard term.wordEndings == wordEndings else {
                continue
            }
            guard abs(
                term.normalized.count - normalized.count,
            ) <= limit else {
                continue
            }

            let distance = Self.distance(
                lhs: normalized,
                rhs: term.normalized,
                limit: limit,
            )
            guard distance <= limit else {
                continue
            }

            if distance < bestDistance {
                runnerUpDistance = bestDistance
                bestDistance = distance
                best = term
            } else if distance < runnerUpDistance {
                runnerUpDistance = distance
            }
        }

        guard let best else {
            return nil
        }
        guard runnerUpDistance - bestDistance >= Self.minimumMargin else {
            return nil
        }
        guard Self.literalWords(
            in: best.text,
            localization: localization,
        ) != Self.literalWords(
            in: window,
            localization: localization,
        ) else {
            return nil
        }

        return best.text
    }

    private static func wordEndings(
        in text: String,
        localization: DSpeechLexiconLocalization,
    ) -> [String] {
        literalWords(
            in: text,
            localization: localization,
        ).map {
            String(
                $0.suffix(
                    2,
                ),
            )
        }
    }

    private static func literalWords(
        in text: String,
        localization: DSpeechLexiconLocalization,
    ) -> [String] {
        var normalized = text.lowercased()
        for (source, target) in localization.literalCharacterReplacements {
            normalized = normalized.replacingOccurrences(
                of: source,
                with: target,
            )
        }
        return normalized.split(
            whereSeparator: {
                !$0.isLetter
            },
        ).map(
            String.init,
        )
    }

    private static func normalize(
        text: String,
        localization: DSpeechLexiconLocalization,
    ) -> [Character] {
        var result: [Character] = []
        result.reserveCapacity(
            text.count,
        )

        for character in text.lowercased() {
            guard character.isLetter || character.isNumber else {
                continue
            }
            guard !localization.ignoredPhoneticCharacters.contains(
                character,
            ) else {
                continue
            }

            let mapped = localization.phoneticCharacterReplacements[
                String(
                    character,
                ),
            ]?.first ?? character
            guard result.last != mapped else {
                continue
            }

            result.append(
                mapped,
            )
        }

        return result
    }

    private static func isNegated(
        text: String,
        localization: DSpeechLexiconLocalization,
    ) -> Bool {
        text.lowercased().split(
            whereSeparator: {
                !$0.isLetter
            },
        ).contains { token in
            token.range(
                of: localization.negationPattern,
                options: [.regularExpression, .caseInsensitive],
            ) != nil
        }
    }

    private static func sides(
        in text: String,
        localization: DSpeechLexiconLocalization,
    ) -> Set<DSpeechLexiconSide> {
        var found: Set<DSpeechLexiconSide> = []
        for token in text.lowercased().split(
            whereSeparator: {
                !$0.isLetter
            },
        ) {
            if token.range(
                of: localization.leftSidePattern,
                options: [.regularExpression, .caseInsensitive],
            ) != nil {
                found.insert(
                    .left,
                )
            }
            if token.range(
                of: localization.rightSidePattern,
                options: [.regularExpression, .caseInsensitive],
            ) != nil {
                found.insert(
                    .right,
                )
            }
        }
        return found
    }

    private static func distance(
        lhs: [Character],
        rhs: [Character],
        limit: Int,
    ) -> Int {
        guard !lhs.isEmpty else {
            return rhs.count
        }
        guard !rhs.isEmpty else {
            return lhs.count
        }

        var previous = Array(
            0 ... rhs.count,
        )
        var current = [Int](
            repeating: 0,
            count: rhs.count + 1,
        )

        for lhsIndex in 1 ... lhs.count {
            current[
                0,
            ] = lhsIndex
            var rowMinimum = current[
                0,
            ]

            for rhsIndex in 1 ... rhs.count {
                let cost = lhs[
                    lhsIndex - 1,
                ] == rhs[
                    rhsIndex - 1,
                ] ? 0 : 1
                current[
                    rhsIndex,
                ] = min(
                    previous[
                        rhsIndex,
                    ] + 1,
                    current[
                        rhsIndex - 1,
                    ] + 1,
                    previous[
                        rhsIndex - 1,
                    ] + cost,
                )
                rowMinimum = min(
                    rowMinimum,
                    current[
                        rhsIndex,
                    ],
                )
            }

            guard rowMinimum <= limit else {
                return limit + 1
            }

            swap(
                &previous,
                &current,
            )
        }

        return previous[
            rhs.count,
        ]
    }

    private static func matchingCase(
        of window: String,
        for replacement: String,
    ) -> String {
        guard let first = window.first, first.isUppercase else {
            return replacement
        }

        return replacement.prefix(
            1,
        ).uppercased() + replacement.dropFirst()
    }

    private static func render(
        replacement: String,
        preservingPunctuationOf window: String,
    ) -> String {
        let canonical = matchingCase(
            of: window,
            for: replacement,
        ).split(
            separator: " ",
        )
        let original = window.split(
            whereSeparator: \.isWhitespace,
        )
        guard canonical.count == original.count else {
            return replacement
        }
        let result = NSMutableString(
            string: window,
        )
        for index in original.indices.reversed() {
            let source = original[
                index,
            ]
            let leading = source.prefix {
                !$0.isLetter && !$0.isNumber
            }
            let trailing = source.reversed().prefix {
                !$0.isLetter && !$0.isNumber
            }.reversed()
            result.replaceCharacters(
                in: NSRange(
                    source.startIndex ..< source.endIndex,
                    in: window,
                ),
                with: String(
                    leading,
                ) + canonical[
                    index,
                ] + String(
                    trailing,
                ),
            )
        }
        return result as String
    }
}
