import SwiftUI

public struct DImageAnnotationMarker: DViewProtocol {
    @EnvironmentObject public var theme: DTheme
    private let title: String
    private let onTap: () -> Void
    private let accessibilityElement: AccessibilityChildBehavior?
    private let accessibilityIdentifier: String?

    public init(
        title: String,
        onTap: @escaping () -> Void,
        accessibilityElement: AccessibilityChildBehavior? = nil,
        accessibilityIdentifier: String? = nil,
    ) {
        self.title = title

        self.onTap = onTap
        self.accessibilityElement = accessibilityElement
        self.accessibilityIdentifier = accessibilityIdentifier
    }

    public var body: some View {
        Group {
            DTextButton(
                action: onTap,
            ) {
                Circle()
                    .fill(
                        color.primaryDefault,
                    )
                    .overlay {
                        Circle().strokeBorder(
                            color.grayscaleBackground,
                            lineWidth: size.s1,
                        )
                    }
                    .frame(
                        width: size.s12,
                        height: size.s12,
                    )
                    .overlay(
                        alignment: .top,
                    ) {
                        DImageAnnotationMarkerTitleLayout(
                            maximumWidth: size.s64 * 3,
                        ) {
                            DText(
                                text: title,
                            )
                            .dStyle(
                                font: typography.textSmall,
                                color: color.grayscaleBackground,
                                alignment: .center,
                            )
                            .lineLimit(
                                2,
                            )
                        }
                        .padding(
                            .horizontal,
                            size.s8,
                        )
                        .padding(
                            .vertical,
                            size.s4,
                        )
                        .background(
                            DCardBackground(
                                cornerRadius: size.s8,
                                material: .ultraThinMaterial,
                            ),
                        )
                        .alignmentGuide(
                            .top,
                        ) { dimensions in
                            dimensions.height + size.s8
                        }
                    }
                    .frame(
                        width: size.s48,
                        height: size.s48,
                    )
                    .contentShape(
                        Circle(),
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
