import SwiftUI

struct DScreenTitleView<Content: View>: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let title: LocalizedStringResource?
    private let subTitle: String?
    private let content: Content

    init(
        title: LocalizedStringResource?,
        subTitle: String?,
        content: Content,
    ) {
        self.title = title
        self.subTitle = subTitle
        self.content = content
    }

    var body: some View {
        VStack(
            spacing: .zero,
        ) {
            if !(content is EmptyView) {
                content
            }
            if let title {
                DText(
                    text: title,
                )
                .dStyle(
                    font: typography.linkSmall,
                    alignment: .center,
                )
            }
            if let subTitle {
                DText(
                    text: subTitle,
                )
                .dStyle(
                    font: typography.textXSmall,
                    color: color.grayscaleLabel,
                    alignment: .center,
                )
            }
        }
    }
}
