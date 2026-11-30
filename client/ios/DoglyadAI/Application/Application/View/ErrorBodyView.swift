import DoglyadAIUI
import SwiftUI

struct ErrorBodyView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let description: String

    init(
        description: String,
    ) {
        self.description = description
    }

    var body: some View {
        VStack(
            spacing: size.s24,
        ) {
            DAssetScaleImage(
                resource: .doglyadAIQuestion,
                widthScale: .regular,
            )

            DText(
                text: description,
            )
            .dStyle(
                font: typography.textSmall,
                color: color.grayscalePlacehold,
                alignment: .center,
            )
            .fixedSize(
                horizontal: false,
                vertical: true,
            )
        }
        .frame(
            maxWidth: .infinity,
        )
    }
}
