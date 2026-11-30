import DoglyadAIUI
import SwiftUI

struct EmptyTemplatesBodyView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let description: LocalizedStringResource

    init(
        description: LocalizedStringResource,
    ) {
        self.description = description
    }

    var body: some View {
        VStack(
            spacing: size.s24,
        ) {
            DAssetScaleImage(
                resource: .doglyadAIFile,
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
