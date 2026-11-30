import SwiftUI

public struct DButton: DViewProtocol {
    @EnvironmentObject public var theme: DTheme
    private let image: ImageResource?
    private let title: LocalizedStringResource?
    private let truncatingTitleSuffix: String?
    private let badge: DButtonBadgeData?
    private let action: () -> Void
    private let isLoading: Bool
    private let isDisabled: Bool
    private let accessibilityElement: AccessibilityChildBehavior?
    private let accessibilityIdentifier: String?

    public init(
        image: ImageResource? = nil,
        title: LocalizedStringResource? = nil,
        truncatingTitleSuffix: String? = nil,
        badge: DButtonBadgeData? = nil,
        action: @escaping () -> Void,
        isLoading: Bool = false,
        isDisabled: Bool = false,
        accessibilityElement: AccessibilityChildBehavior? = nil,
        accessibilityIdentifier: String? = nil,
    ) {
        self.image = image
        self.title = title
        self.truncatingTitleSuffix = truncatingTitleSuffix
        self.badge = badge

        self.action = action
        self.isLoading = isLoading
        self.isDisabled = isDisabled
        self.accessibilityElement = accessibilityElement
        self.accessibilityIdentifier = accessibilityIdentifier
    }

    public var body: some View {
        Group {
            Button(
                action: isLoading || isDisabled ? {} : action,
            ) {
                if isLoading {
                    ProgressView()
                } else if let badge {
                    DBadge(
                        title: badge.title,
                        isVisible: badge.isVisible,
                        isShimmering: badge.isShimmering,
                    ) {
                        DButtonLabelView(
                            image: image,
                            title: title,
                            truncatingTitleSuffix: truncatingTitleSuffix,
                        )
                    }
                } else {
                    DButtonLabelView(
                        image: image,
                        title: title,
                        truncatingTitleSuffix: truncatingTitleSuffix,
                    )
                }
            }
            .disabled(
                isDisabled,
            )
            .animation(
                theme.animation,
                value: isLoading,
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

public extension DButton {
    func dStyle(
        type: DButtonStyleType,
    ) -> some View {
        modifier(
            DButtonModifier(
                type: type,
            ),
        )
    }
}

#Preview {
    @Previewable @State var isLoading = false

    DScreen { _, _ in
        VStack {
            DButton(
                image: .bag,
                title: "Primary button",
                action: {
                    isLoading.toggle()
                },
                isLoading: isLoading,
            )
            .dStyle(
                type: .primaryButton,
            )

            DButton(
                image: .camera,
                action: {
                    isLoading.toggle()
                },
                isLoading: isLoading,
            )
            .dStyle(
                type: .primaryCircle,
            )

            DButton(
                image: .alertInfo,
                title: "Primary chip",
                action: {
                    isLoading.toggle()
                },
                isLoading: isLoading,
            )
            .dStyle(
                type: .primaryChip,
            )

            DButton(
                image: .alertInfo,
                action: {
                    isLoading.toggle()
                },
                isLoading: isLoading,
            )
            .dStyle(
                type: .circle,
            )

            DButton(
                image: .atSign,
                title: "Some card",
                action: {
                    isLoading.toggle()
                },
                isLoading: isLoading,
            )
            .dStyle(
                type: .card,
            )

            DButton(
                image: .send,
                title: "Text button",
                action: {
                    isLoading.toggle()
                },
                isLoading: isLoading,
            )
            .dStyle(
                type: .primaryText,
            )

            DButton(
                image: .send,
                title: "Text weak button",
                action: {
                    isLoading.toggle()
                },
                isLoading: isLoading,
            )
            .dStyle(
                type: .textWeak,
            )

            DButton(
                image: .send,
                title: "Send to",
                truncatingTitleSuffix: "ekaterinaabramova10@mosmedzdrav.ru",
                action: {},
            )
            .dStyle(
                type: .primaryText,
            )

            DButton(
                image: .send,
                title: "Badged text weak button",
                badge: DButtonBadgeData(
                    title: "Pro",
                    isShimmering: true,
                ),
                action: {
                    isLoading.toggle()
                },
                isLoading: isLoading,
            )
            .dStyle(
                type: .primaryButton,
            )

            DButton(
                image: .bag,
                title: "Disabled button",
                action: {},
                isDisabled: true,
            )
            .dStyle(
                type: .primaryButton,
            )
        }
        .padding()
    }
    .dThemeWrapper()
}
