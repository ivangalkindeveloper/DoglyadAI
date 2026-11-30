import SwiftUI

public struct DInfoBottomSheet<Content: View>: DViewProtocol {
    @EnvironmentObject public var theme: DTheme
    private let fraction: Double
    private let title: LocalizedStringResource
    private let image: ImageResource
    private let description: LocalizedStringResource
    private let content: Content
    private let buttonTitle: LocalizedStringResource
    private let onTap: () -> Void
    private let isLoading: Bool
    private let accessibilityElement: AccessibilityChildBehavior?
    private let accessibilityIdentifier: String?

    public init(
        fraction: Double = 0.3,
        title: LocalizedStringResource,
        image: ImageResource,
        description: LocalizedStringResource,
        @ViewBuilder content: () -> Content,
        buttonTitle: LocalizedStringResource,
        onTap: @escaping () -> Void,
        isLoading: Bool = false,
        accessibilityElement: AccessibilityChildBehavior? = nil,
        accessibilityIdentifier: String? = nil,
    ) {
        self.fraction = fraction
        self.title = title
        self.image = image
        self.description = description
        self.content = content()
        self.buttonTitle = buttonTitle

        self.onTap = onTap
        self.isLoading = isLoading
        self.accessibilityElement = accessibilityElement
        self.accessibilityIdentifier = accessibilityIdentifier
    }

    public init(
        fraction: Double = 0.3,
        title: LocalizedStringResource,
        image: ImageResource,
        description: LocalizedStringResource,
        buttonTitle: LocalizedStringResource,
        onTap: @escaping () -> Void,
        isLoading: Bool = false,
        accessibilityElement: AccessibilityChildBehavior? = nil,
        accessibilityIdentifier: String? = nil,
    ) where Content == EmptyView {
        self.init(
            fraction: fraction,
            title: title,
            image: image,
            description: description,
            content: {
                EmptyView()
            },
            buttonTitle: buttonTitle,
            onTap: onTap,
            isLoading: isLoading,
            accessibilityElement: accessibilityElement,
            accessibilityIdentifier: accessibilityIdentifier,
        )
    }

    public var body: some View {
        Group {
            DBottomSheet(
                title: title,
                fraction: fraction,
            ) { toolbarHeight, bottomHeight in
                VStack(
                    spacing: size.s24,
                ) {
                    DAssetScaleImage(
                        resource: image,
                        widthScale: .compact,
                    )

                    DText(
                        text: description,
                    )
                    .dStyle(
                        font: typography.textSmall,
                        color: color.grayscalePlacehold,
                        alignment: .center,
                    )
                    .fixedSize(
                        horizontal: false,
                        vertical: true,
                    )

                    content
                }
                .frame(
                    maxWidth: .infinity,
                    maxHeight: .infinity,
                )
                .padding(
                    .top,
                    toolbarHeight + size.s24,
                )
                .padding(
                    .bottom,
                    bottomHeight + size.s24,
                )
                .padding(
                    .horizontal,
                    size.s16,
                )
            } bottom: {
                DButton(
                    title: buttonTitle,
                    action: onTap,
                    isLoading: isLoading,
                )
                .dStyle(
                    type: .primaryButton,
                )
                .padding(
                    .horizontal,
                    size.s16,
                )
            }
        }
        .modifier(
            DAccessibilityModifier(
                element: accessibilityElement,
                identifier: accessibilityIdentifier,
            ),
        )
    }
}
