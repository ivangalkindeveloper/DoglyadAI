import Foundation

enum DNeuralUltrasoundDictationObservationCue {
    static func pattern(
        localization: DNeuralUltrasoundDictationLocalization,
    ) -> String {
        localization.pattern(
            key: .observationCue,
        )
    }

    static func removeFraming(
        from text: String,
        localization: DNeuralUltrasoundDictationLocalization,
    ) -> String {
        text.replacingOccurrences(
            of: #"^\s*(?:"# + localization.pattern(
                key: .observationFraming,
            ) + #")\s*[,.:—-]?\s*"#,
            with: "",
            options: [.regularExpression, .caseInsensitive],
        )
    }
}
