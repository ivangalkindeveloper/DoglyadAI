import DoglyadAIUI
import SwiftUI

struct NewVersionView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let onTapUpdate: () -> Void

    init(
        onTapUpdate: @escaping () -> Void,
    ) {
        self.onTapUpdate = onTapUpdate
    }

    var body: some View {
        DScreen(
            title: .newVersionTitle,
            onTapBack: nil,
            content: { toolbarHeight, bottomHeight in
                VStack(
                    spacing: .zero,
                ) {
                    Spacer()

                    DAssetScaleImage(
                        resource: .doglyadAIStars,
                        widthScale: .regular,
                    )

                    DText(
                        text: .newVersionUpdateDescription,
                    )
                    .dStyle(
                        font: typography.linkSmall,
                        alignment: .center,
                    )
                    .padding(
                        .bottom,
                        size.s16,
                    )

                    DText(
                        text: .newVersionAvailabilityDescription,
                    )
                    .dStyle(
                        font: typography.textSmall,
                        color: color.grayscalePlacehold,
                        alignment: .center,
                    )

                    Spacer()
                }
                .padding(
                    .top,
                    toolbarHeight,
                )
                .padding(
                    size.s16,
                )
                .padding(
                    .bottom,
                    bottomHeight,
                )
            },
            bottom: {
                DButton(
                    title: .buttonUpdate,
                    action: onTapUpdate,
                )
                .dStyle(
                    type: .primaryButton,
                )
                .padding(
                    size.s16,
                )
            },
        )
    }
}
