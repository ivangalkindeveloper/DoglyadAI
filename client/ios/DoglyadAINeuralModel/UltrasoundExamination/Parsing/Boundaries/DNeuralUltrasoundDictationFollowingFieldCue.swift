import Foundation

enum DNeuralUltrasoundDictationFollowingFieldCue {
    static func recordPattern(
        localization: DNeuralUltrasoundDictationLocalization,
    ) -> String {
        localization.pattern(
            key: .recordCue,
        )
    }

    static func patientPattern(
        localization: DNeuralUltrasoundDictationLocalization,
    ) -> String {
        localization.pattern(
            key: .followingPatientCue,
        )
    }

    static func isInsideDescription(
        text: String,
        localization: DNeuralUltrasoundDictationLocalization,
    ) -> Bool {
        text.range(
            of: #"(?:[.;]|\n)\s*(?:"# + recordPattern(
                localization: localization,
            ) + #"|"# + patientPattern(
                localization: localization,
            ) + #")"#,
            options: [.regularExpression, .caseInsensitive],
        ) != nil
    }
}
