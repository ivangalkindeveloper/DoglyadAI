import SwiftUI

public struct DButtonBadgeData {
    let title: LocalizedStringResource
    let isVisible: Bool
    let isShimmering: Bool

    public init(
        title: LocalizedStringResource,
        isVisible: Bool = true,
        isShimmering: Bool = false,
    ) {
        self.title = title
        self.isVisible = isVisible
        self.isShimmering = isShimmering
    }
}
