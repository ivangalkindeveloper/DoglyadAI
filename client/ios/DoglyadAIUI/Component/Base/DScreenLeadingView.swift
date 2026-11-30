import SwiftUI

struct DScreenLeadingView<Content: View>: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let onTapBack: (() -> Void)?
    private let content: Content

    init(
        onTapBack: (() -> Void)?,
        content: Content,
    ) {
        self.onTapBack = onTapBack
        self.content = content
    }

    var body: some View {
        HStack(
            spacing: size.s8,
        ) {
            if let onTapBack {
                DButton(
                    image: .back,
                    action: onTapBack,
                    accessibilityIdentifier: "navigation.back",
                )
                .dStyle(
                    type: .circle,
                )
            }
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
