import DoglyadAIUI
import SwiftUI

struct ReportDetailExpandableTextView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let text: String
    private let backgroundColor: Color
    private let collapsedLineLimit: Int

    init(
        text: String,
        backgroundColor: Color,
        collapsedLineLimit: Int = 3,
    ) {
        self.text = text
        self.backgroundColor = backgroundColor
        self.collapsedLineLimit = collapsedLineLimit
    }

    var body: some View {
        ExpandableContentView(
            text: text,
            backgroundColor: backgroundColor,
            collapsedLineLimit: collapsedLineLimit,
            collapsedFontSize: 14,
            collapsedLineSpacing: 0,
            onTapContent: nil,
        ) {
            DText(
                text: text,
            )
            .dStyle(
                font: typography.textSmall,
                alignment: .leading,
            )
        }
    }
}
