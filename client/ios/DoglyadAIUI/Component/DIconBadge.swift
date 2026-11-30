import SwiftUI

public struct DIconBadge: DViewProtocol {
    @EnvironmentObject public var theme: DTheme
    private let resource: ImageResource
    private let iconColor: Color
    private let backgroundColor: Color
    private let accessibilityElement: AccessibilityChildBehavior?
    private let accessibilityIdentifier: String?

    public init(
        resource: ImageResource,
        iconColor: Color,
        backgroundColor: Color,
        accessibilityElement: AccessibilityChildBehavior? = nil,
        accessibilityIdentifier: String? = nil,
    ) {
        self.resource = resource
        self.iconColor = iconColor
        self.backgroundColor = backgroundColor
        self.accessibilityElement = accessibilityElement
        self.accessibilityIdentifier = accessibilityIdentifier
    }

    public var body: some View {
        Group {
            DIcon(
                resource: resource,
                color: iconColor,
                height: size.s12,
            )
            .padding(
                size.s4,
            )
            .background(
                backgroundColor,
                in: Circle(),
            )
        }
        .modifier(
            DAccessibilityModifier(
                element: accessibilityElement,
                identifier: accessibilityIdentifier,
            ),
        )
    }
}
