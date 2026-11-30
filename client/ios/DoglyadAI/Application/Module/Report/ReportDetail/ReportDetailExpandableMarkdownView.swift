import DoglyadAIUI
import SwiftUI

struct ReportDetailExpandableMarkdownView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let text: String
    private let backgroundColor: Color
    private let collapsedLineLimit: Int
    private let onTapContent: (() -> Void)?
    private let isDisabled: Bool

    init(
        text: String,
        backgroundColor: Color,
        collapsedLineLimit: Int = 3,
        onTapContent: (() -> Void)? = nil,
        isDisabled: Bool = false,
    ) {
        self.text = text
        self.backgroundColor = backgroundColor
        self.collapsedLineLimit = collapsedLineLimit
        self.onTapContent = onTapContent
        self.isDisabled = isDisabled
    }

    var body: some View {
        ExpandableContentView(
            text: text,
            backgroundColor: backgroundColor,
            collapsedLineLimit: collapsedLineLimit,
            onTapContent: onTapContent,
            content: {
                DMarkdown(
                    content: text,
                )
            },
            isDisabled: isDisabled,
        )
    }
}
