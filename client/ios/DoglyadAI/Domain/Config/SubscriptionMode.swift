import Foundation

struct SubscriptionMode: Codable, Equatable {
    let type: Mode
    let tier: SubscriptionType?

    init() {
        type = .standard
        tier = nil
    }

    init(
        from decoder: Decoder,
    ) throws {
        let values = try decoder.container(
            keyedBy: CodingKeys.self,
        )
        type = try values.decode(
            Mode.self,
            forKey: .type,
        )
        tier = try values.decodeIfPresent(
            SubscriptionType.self,
            forKey: .tier,
        )
        switch (type, tier) {
        case (.standard, .none), (.fullAccess, .pro): break
        default:
            throw DecodingError.dataCorruptedError(
                forKey: .tier,
                in: values,
                debugDescription: "Invalid tier for subscription mode",
            )
        }
    }

    var isFullAccess: Bool {
        type == .fullAccess
    }

    func availability(
        of feature: SubscriptionPaidFeature,
        status: SubscriptionStatus?,
    ) -> SubscriptionFeatureAvailability {
        isFullAccess ? .available : status?.availability(
            of: feature,
        ) ?? .unavailable
    }

    enum Mode: String, Codable { case standard, fullAccess }
}
