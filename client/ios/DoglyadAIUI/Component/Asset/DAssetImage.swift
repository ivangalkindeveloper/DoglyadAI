import SwiftUI

public struct DAssetImage: DViewProtocol {
    @EnvironmentObject public var theme: DTheme
    private let resource: ImageResource
    private let contentMode: ContentMode
    private let accessibilityElement: AccessibilityChildBehavior?
    private let accessibilityIdentifier: String?

    public init(
        resource: ImageResource,
        contentMode: ContentMode = .fit,
        accessibilityElement: AccessibilityChildBehavior? = nil,
        accessibilityIdentifier: String? = nil,
    ) {
        self.resource = resource
        self.contentMode = contentMode
        self.accessibilityElement = accessibilityElement
        self.accessibilityIdentifier = accessibilityIdentifier
    }

    public var body: some View {
        Image(
            resource,
        )
        .resizable()
        .aspectRatio(
            contentMode: contentMode,
        )
        .modifier(
            DAccessibilityModifier(
                element: accessibilityElement,
                identifier: accessibilityIdentifier,
            ),
        )
    }
}
