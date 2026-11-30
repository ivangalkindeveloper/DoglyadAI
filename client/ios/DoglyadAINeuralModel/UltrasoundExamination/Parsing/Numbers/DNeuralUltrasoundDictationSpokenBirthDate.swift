import Foundation

enum DNeuralUltrasoundDictationSpokenBirthDate {
    static func parse(
        quote: String,
        locale: Locale,
        localization: DNeuralUltrasoundDictationLocalization,
    ) -> Date? {
        let birthCue = localization.pattern(
            key: .spokenBirthCue,
        )
        guard quote.range(
            of: birthCue,
            options: .regularExpression,
        ) != nil else {
            return nil
        }
        let digitsText = quote.replacingOccurrences(
            of: birthCue,
            with: "",
            options: .regularExpression,
        )
        .trimmingCharacters(
            in: .whitespacesAndNewlines.union(
                .punctuationCharacters,
            ),
        )
        if digitsText.range(
            of: localization.pattern(
                key: .groupedNumericBirthDate,
            ),
            options: [.regularExpression, .caseInsensitive],
        ) != nil,
            let parsed = try? DNeuralVoiceFieldValue.parse(
                fieldId: .patientDateOfBirth,
                text: digitsText,
                locale: locale,
                localization: localization,
            ),
            case let .date(
                date,
            ) = parsed
        {
            return date
        }

        let calendarPattern = #"^((?:19|20)\d{2})[-,\s]*(\d{2})[-,\s]*(\d{2})$"#
        if let expression = try? NSRegularExpression(
            pattern: calendarPattern,
        ),
            let match = expression.firstMatch(
                in: digitsText,
                range: NSRange(
                    digitsText.startIndex ..< digitsText.endIndex,
                    in: digitsText,
                ),
            ),
            let year = Range(
                match.range(
                    at: 1,
                ),
                in: digitsText,
            ),
            let month = Range(
                match.range(
                    at: 2,
                ),
                in: digitsText,
            ),
            let day = Range(
                match.range(
                    at: 3,
                ),
                in: digitsText,
            )
        {
            let iso = "\(digitsText[year])-\(digitsText[month])-\(digitsText[day])"
            if let value = try? DNeuralVoiceFieldValue.parse(
                fieldId: .patientDateOfBirth,
                text: iso,
                locale: locale,
                localization: localization,
            ),
                case let .date(
                    date,
                ) = value
            {
                return date
            }
        }

        if digitsText.range(
            of: #"^[\d\s,.\-–—]+$"#,
            options: .regularExpression,
        ) != nil {
            let digits = String(
                digitsText.filter(
                    \.isNumber,
                ),
            )
            if digits.count == 8, digits.hasPrefix(
                "19",
            ) || digits.hasPrefix(
                "20",
            ) {
                let iso = "\(digits.prefix(4))-\(digits.dropFirst(4).prefix(2))-\(digits.suffix(2))"
                if let value = try? DNeuralVoiceFieldValue.parse(
                    fieldId: .patientDateOfBirth,
                    text: iso,
                    locale: locale,
                    localization: localization,
                ),
                    case let .date(
                        date,
                    ) = value
                {
                    return date
                }
            }
        }

        if let digits = DNeuralSpokenDigitSequence.parse(
            text: digitsText,
            locale: locale,
            localization: localization.numbers,
        ),
            digits.count == 8, digits.hasPrefix(
                "19",
            ) || digits.hasPrefix(
                "20",
            )
        {
            let iso = "\(digits.prefix(4))-\(digits.dropFirst(4).prefix(2))-\(digits.suffix(2))"
            if let value = try? DNeuralVoiceFieldValue.parse(
                fieldId: .patientDateOfBirth,
                text: iso,
                locale: locale,
                localization: localization,
            ),
                case let .date(
                    date,
                ) = value
            {
                return date
            }
        }
        let groups = digitsText.split(
            separator: ",",
            omittingEmptySubsequences: false,
        )
        guard groups.count == 3 else {
            return nil
        }
        let digits = groups.compactMap { group in
            DNeuralSpokenDigitSequence.parse(
                text: group.trimmingCharacters(
                    in: .whitespacesAndNewlines.union(
                        .punctuationCharacters,
                    ),
                ),
                locale: locale,
                localization: localization.numbers,
            )
        }
        guard digits.count == 3, digits[
            0,
        ].count == 4, digits[
            1,
        ].count == 2, digits[
            2,
        ].count == 2,
            let value = try? DNeuralVoiceFieldValue.parse(
                fieldId: .patientDateOfBirth,
                text: "\(digits[0])-\(digits[1])-\(digits[2])",
                locale: locale,
                localization: localization,
            ),
            case let .date(
                date,
            ) = value
        else {
            return nil
        }
        return date
    }
}
