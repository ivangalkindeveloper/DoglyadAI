import Foundation

enum SubscriptionType: String, Codable, Equatable, Comparable {
    case base
    case pro

    private var priority: Int {
        switch self {
        case .base: 0
        case .pro: 1
        }
    }

    static func < (
        lhs: SubscriptionType,
        rhs: SubscriptionType,
    ) -> Bool {
        lhs.priority < rhs.priority
    }
}
