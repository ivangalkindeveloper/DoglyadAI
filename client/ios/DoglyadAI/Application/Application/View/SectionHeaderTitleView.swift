import DoglyadAIUI
import SwiftUI

struct SectionHeaderTitleView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let title: SectionHeaderTitle

    init(
        title: SectionHeaderTitle,
    ) {
        self.title = title
    }

    var body: some View {
        switch title {
        case let .localized(
            value,
        ):
            DText(
                text: value,
            )
            .dStyle(
                font: typography.linkXSmall,
            )
        case let .verbatim(
            value,
        ):
            DText(
                text: value,
            )
            .dStyle(
                font: typography.linkXSmall,
            )
        }
    }
}
