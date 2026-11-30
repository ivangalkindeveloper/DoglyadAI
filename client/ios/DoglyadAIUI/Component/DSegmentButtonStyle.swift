import SwiftUI

public struct DSegmentButtonStyle: ButtonStyle {
    @EnvironmentObject private var theme: DTheme
    private let isConditionSatisfied: Bool

    public init(
        isConditionSatisfied: Bool,
    ) {
        self.isConditionSatisfied = isConditionSatisfied
    }

    private var color: DColor {
        theme.color
    }

    private var size: DSize {
        theme.size
    }

    private var typography: DTypography {
        theme.typography
    }

    @ViewBuilder
    private var background: some View {
        if isConditionSatisfied {
            Capsule()
                .fill(
                    color.gradientPrimaryWeak,
                )
        } else {
            Capsule()
                .fill(
                    color.grayscaleBackground,
                )
        }
    }

    private var foregroundColor: Color {
        isConditionSatisfied ? color.grayscaleBackground : color.grayscaleHeader
    }

    public func makeBody(
        configuration: Configuration,
    ) -> some View {
        configuration.label
            .padding(
                size.s8,
            )
            .frame(
                maxWidth: .infinity,
            )
            .background(
                background,
            )
            .foregroundColor(
                foregroundColor,
            )
            .foregroundStyle(
                foregroundColor,
            )
            .opacity(
                configuration.isPressed ? 0.6 : 1,
            )
            .animation(
                .easeOut(
                    duration: 0.1,
                ),
                value: configuration.isPressed,
            )
    }
}
