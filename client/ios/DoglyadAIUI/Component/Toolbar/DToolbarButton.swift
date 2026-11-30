import SwiftUI

public struct DToolbarButton: DViewProtocol {
    @EnvironmentObject public var theme: DTheme
    private let style: Style
    private let badge: DButtonBadgeData?
    private let content: Content
    private let action: () -> Void
    private let isDisabled: Bool
    private let accessibilityElement: AccessibilityChildBehavior?
    private let accessibilityIdentifier: String?

    public init(
        style: Style,
        badge: DButtonBadgeData? = nil,
        content: Content,
        action: @escaping () -> Void,
        isDisabled: Bool = false,
        accessibilityElement: AccessibilityChildBehavior? = nil,
        accessibilityIdentifier: String? = nil,
    ) {
        self.style = style
        self.badge = badge
        self.content = content

        self.action = action
        self.isDisabled = isDisabled
        self.accessibilityElement = accessibilityElement
        self.accessibilityIdentifier = accessibilityIdentifier
    }

    public var body: some View {
        Group {
            Button(
                action: action,
            ) {
                if let badge {
                    DBadge(
                        title: badge.title,
                        isVisible: badge.isVisible,
                        isShimmering: badge.isShimmering,
                    ) {
                        DToolbarButtonLabelView(
                            style: style,
                            content: content,
                        )
                    }
                } else {
                    DToolbarButtonLabelView(
                        style: style,
                        content: content,
                    )
                }
            }
            .buttonStyle(
                .plain,
            )
        }
        .disabled(
            isDisabled,
        )
        .modifier(
            DAccessibilityModifier(
                element: accessibilityElement,
                identifier: accessibilityIdentifier,
            ),
        )
    }

    public enum Style {
        case grayscaleHeader
        case primaryDefault
    }

    public enum Content {
        case icon(ImageResource)

        case text(LocalizedStringResource)
    }
}

#Preview {
    HStack(
        spacing: .zero,
    ) {
        DToolbarButton(
            style: .grayscaleHeader,
            badge: DButtonBadgeData(
                title: "Pro",
                isShimmering: true,
            ),
            content: .icon(
                .microphone,
            ),
            action: {},
        )

        DToolbarButton(
            style: .primaryDefault,
            content: .text(
                "Generate",
            ),
            action: {},
        )
    }
    .dThemeWrapper()
}
