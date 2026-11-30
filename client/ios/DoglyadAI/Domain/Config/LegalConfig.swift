import Foundation

struct LegalConfig: Codable, Equatable {
    let legalDate: Date
    let privacyPolicyUrl: URL
    let termsAndConditionsUrl: URL

    init(
        legalDate: Date,
        privacyPolicyUrl: URL,
        termsAndConditionsUrl: URL,
    ) {
        self.legalDate = legalDate
        self.privacyPolicyUrl = privacyPolicyUrl
        self.termsAndConditionsUrl = termsAndConditionsUrl
    }
}

extension LegalConfig {
    static let `default` = LegalConfig(
        legalDate: .distantPast,
        privacyPolicyUrl: URL(
            string: "https://ivangalkindeveloper.github.io/DoglyadAI/legal/privacy-policy",
        )!,
        termsAndConditionsUrl: URL(
            string: "https://ivangalkindeveloper.github.io/DoglyadAI/legal/terms-and-conditions",
        )!,
    )
}
