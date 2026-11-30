import SwiftUI

struct DTextModifier: ViewModifier {
    @EnvironmentObject private var theme: DTheme
    private let font: Font?
    private let color: Color?
    private let alignment: TextAlignment?

    init(
        font: Font?,
        color: Color?,
        alignment: TextAlignment?,
    ) {
        self.font = font
        self.color = color
        self.alignment = alignment
    }

    private var typography: DTypography {
        theme.typography
    }

    func body(
        content: Content,
    ) -> some View {
        content
            .font(
                font ?? typography.textMedium,
            )
            .foregroundStyle(
                color ?? theme.color.grayscaleHeader,
            )
            .multilineTextAlignment(
                alignment ?? .leading,
            )
    }
}
