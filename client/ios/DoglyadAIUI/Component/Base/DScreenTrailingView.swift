import SwiftUI

struct DScreenTrailingView<Content: View>: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let content: Content

    init(
        content: Content,
    ) {
        self.content = content
    }

    var body: some View {
        HStack(
            spacing: size.s8,
        ) {
            if !(content is EmptyView) {
                content
            }
        }
        .frame(
            width: size.s56,
            height: size.s56,
        )
    }
}
