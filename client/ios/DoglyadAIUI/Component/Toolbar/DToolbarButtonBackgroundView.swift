import SwiftUI

struct DToolbarButtonBackgroundView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let style: DToolbarButton.Style

    init(
        style: DToolbarButton.Style,
    ) {
        self.style = style
    }

    var body: some View {
        switch style {
        case .grayscaleHeader:
            Capsule()
                .fill(
                    .ultraThinMaterial,
                )
        case .primaryDefault:
            Capsule()
                .fill(
                    color.gradientPrimaryWeak,
                )
        }
    }
}
