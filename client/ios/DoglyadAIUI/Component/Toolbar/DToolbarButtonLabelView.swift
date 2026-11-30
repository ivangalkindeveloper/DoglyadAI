import SwiftUI

struct DToolbarButtonLabelView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let style: DToolbarButton.Style
    private let content: DToolbarButton.Content

    init(
        style: DToolbarButton.Style,
        content: DToolbarButton.Content,
    ) {
        self.style = style
        self.content = content
    }

    private var foregroundColor: Color {
        switch style {
        case .grayscaleHeader:
            color.grayscaleHeader
        case .primaryDefault:
            color.grayscaleBackground
        }
    }

    var body: some View {
        Group {
            switch content {
            case let .icon(
                icon,
            ):
                DIcon(
                    resource: icon,
                    color: foregroundColor,
                )
            case let .text(
                text,
            ):
                DText(
                    text: text,
                )
                .dStyle(
                    font: typography.linkSmall,
                    color: foregroundColor,
                )
                .lineLimit(
                    1,
                )
                .padding(
                    .horizontal,
                    size.s12,
                )
            }
        }
        .frame(
            minWidth: size.s40,
            minHeight: size.s40,
        )
        .background {
            DToolbarButtonBackgroundView(
                style: style,
            )
        }
        .frame(
            minWidth: size.s48,
            minHeight: size.s48,
        )
        .contentShape(
            Rectangle(),
        )
    }
}
