import Foundation

struct WorkSettingsConfig: Codable, Equatable {
    let emailMaxLength: Int

    init(
        emailMaxLength: Int,
    ) {
        self.emailMaxLength = emailMaxLength
    }
}

extension WorkSettingsConfig {
    static let `default` = WorkSettingsConfig(
        emailMaxLength: .max,
    )
}
