import Foundation

extension DNeuralVoiceGender {
    static func fromSpokenWord(
        text: String,
        localization: DNeuralUltrasoundDictationLocalization,
    ) -> Self? {
        if localization.matches(
            key: .maleValue,
            text: text,
        ) {
            return .male
        }
        if localization.matches(
            key: .femaleValue,
            text: text,
        ) {
            return .female
        }
        return nil
    }

    static func isIsolatedSpokenWord(
        text: String,
        localization: DNeuralUltrasoundDictationLocalization,
    ) -> Bool {
        fromSpokenWord(
            text: text,
            localization: localization,
        ) != nil
    }
}
