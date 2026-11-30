import Foundation

struct ScanSpeechConfig: Codable, Equatable {
    let transcriptMaxLength: Int

    init(
        transcriptMaxLength: Int,
    ) {
        self.transcriptMaxLength = transcriptMaxLength
    }
}

extension ScanSpeechConfig {
    static let `default` = ScanSpeechConfig(
        transcriptMaxLength: .max,
    )
}
