import Foundation

struct UpdateConfig: Codable, Equatable {
    let appleUpdateUrl: URL

    init(
        appleUpdateUrl: URL,
    ) {
        self.appleUpdateUrl = appleUpdateUrl
    }
}

extension UpdateConfig {
    static let `default` = UpdateConfig(
        appleUpdateUrl: URL(
            string: "https://example.invalid/apple",
        )!,
    )
}
