import Foundation

enum DNeuralUltrasoundDictationIdentifierCue {
    static func pattern(
        localization: DNeuralUltrasoundDictationLocalization,
    ) -> String {
        localization.pattern(
            key: .identifierCue,
        )
    }
}
