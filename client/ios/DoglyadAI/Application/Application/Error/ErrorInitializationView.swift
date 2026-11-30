import DoglyadAIUI
import SwiftUI

struct ErrorInitializationView<Description: View>: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let title: LocalizedStringResource
    private let description: () -> Description

    init(
        title: LocalizedStringResource,
        description: @escaping () -> Description,
    ) {
        self.title = title
        self.description = description
    }

    var body: some View {
        VStack(
            alignment: .center,
            spacing: .zero,
        ) {
            Spacer()

            DAssetScaleImage(
                resource: .doglyadAIQuestion,
                widthScale: .regular,
            )
            .frame(
                maxWidth: .infinity,
                alignment: .center,
            )
            .padding(
                size.s16,
            )

            DText(
                text: title,
            )
            .dStyle(
                font: typography.linkMedium,
                alignment: .center,
            )
            .padding(
                .bottom,
                size.s16,
            )

            description()
                .frame(
                    maxWidth: .infinity,
                )
                .padding(
                    .horizontal,
                    size.s14,
                )
                .padding(
                    .bottom,
                    size.s16,
                )

            Spacer()
        }
        .padding(
            size.s16,
        )
    }
}
