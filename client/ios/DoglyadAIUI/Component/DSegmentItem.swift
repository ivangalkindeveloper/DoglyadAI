import SwiftUI

public struct DSegmentItem<T: Equatable>: Identifiable {
    public let id: UUID = .init()
    let value: T
    let title: LocalizedStringResource
    let action: () -> Void

    public init(
        value: T,
        title: LocalizedStringResource,
        action: @escaping () -> Void,
    ) {
        self.value = value
        self.title = title
        self.action = action
    }
}
