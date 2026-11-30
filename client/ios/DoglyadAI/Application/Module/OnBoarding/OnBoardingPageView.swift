import DoglyadAIUI
import SwiftUI

struct OnBoardingPageView<BottomContent: View>: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let tag: Int
    private let title: LocalizedStringResource
    private let image: ImageResource
    private let description: LocalizedStringResource
    private let bottomContent: BottomContent

    init(
        tag: Int,
        title: LocalizedStringResource,
        image: ImageResource,
        description: LocalizedStringResource,
        @ViewBuilder bottomContent: @escaping () -> BottomContent = {
            EmptyView()
        },
    ) {
        self.tag = tag
        self.title = title
        self.image = image
        self.description = description
        self.bottomContent = bottomContent()
    }

    var body: some View {
        VStack(
            alignment: .leading,
            spacing: .zero,
        ) {
            DText(
                text: title,
            )
            .dStyle(
                font: typography.displayLargeBold,
            )
            .padding(
                .bottom,
                size.s16,
            )

            Spacer()

            DAssetScaleImage(
                resource: image,
                widthScale: .regular,
            )
            .frame(
                maxWidth: .infinity,
                maxHeight: .infinity,
                alignment: .center,
            )
            .padding(
                size.s16,
            )

            Spacer()

            DText(
                text: description,
            )
            .dStyle(
                font: typography.textMedium,
                alignment: .leading,
            )

            bottomContent
        }
        .frame(
            maxWidth: .infinity,
            maxHeight: .infinity,
        )
        .tag(
            tag,
        )
    }
}
