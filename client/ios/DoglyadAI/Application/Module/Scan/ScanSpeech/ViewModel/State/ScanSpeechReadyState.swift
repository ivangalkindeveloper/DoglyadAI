import DoglyadAISpeech

@MainActor
final class ScanSpeechReadyState: ScanSpeechStateProtocol, @MainActor Equatable {
    init() {}

    static func == (
        _: ScanSpeechReadyState,
        _: ScanSpeechReadyState,
    ) -> Bool {
        true
    }
}
