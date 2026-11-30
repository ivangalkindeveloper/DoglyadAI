import Foundation

enum DNeuralUltrasoundDictationSectionCue {
    static func complaint(
        localization: DNeuralUltrasoundDictationLocalization,
    ) -> String {
        localization.pattern(
            key: .complaintCue,
        )
    }

    static func measurement(
        localization: DNeuralUltrasoundDictationLocalization,
    ) -> String {
        localization.pattern(
            key: .measurementCue,
        )
    }
}
