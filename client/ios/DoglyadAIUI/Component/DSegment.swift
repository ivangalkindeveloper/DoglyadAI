import SwiftUI

public struct DSegment<T: Equatable>: DViewProtocol {
    @EnvironmentObject public var theme: DTheme
    private let currentValue: T?
    private let items: [DSegmentItem<T>]
    private let isDisabled: Bool
    private let accessibilityElement: AccessibilityChildBehavior?
    private let accessibilityIdentifier: String?

    public init(
        currentValue: T?,
        items: [DSegmentItem<T>],
        isDisabled: Bool = false,
        accessibilityElement: AccessibilityChildBehavior? = nil,
        accessibilityIdentifier: String? = nil,
    ) {
        self.currentValue = currentValue
        self.items = items
        self.isDisabled = isDisabled
        self.accessibilityElement = accessibilityElement
        self.accessibilityIdentifier = accessibilityIdentifier
    }

    public var body: some View {
        Group {
            HStack(
                spacing: size.s8,
            ) {
                ForEach(
                    items,
                ) { item in
                    Button(
                        action: item.action,
                    ) {
                        Text(
                            item.title,
                        )
                        .font(
                            typography.linkSmall,
                        )
                    }
                    .buttonStyle(
                        DSegmentButtonStyle(
                            isConditionSatisfied: currentValue == item.value,
                        ),
                    )
                }
            }
            .animation(
                .easeOut(
                    duration: 0.1,
                ),
                value: currentValue,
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
}

#Preview {
    @Previewable @State var value = ""

    DScreen { _, _ in
        DSegment<String>(
            currentValue: value,
            items: [
                DSegmentItem<String>(
                    value: "Apple",
                    title: "Value - Apple",
                    action: {
                        value = "Apple"
                    },
                ),
                DSegmentItem<String>(
                    value: "Cherry",
                    title: "Value - Cherry",
                    action: {
                        value = "Cherry"
                    },
                ),
            ],
        )
        .redacted(
            reason: .placeholder,
        )
        .padding()
    }
    .dThemeWrapper()
}
