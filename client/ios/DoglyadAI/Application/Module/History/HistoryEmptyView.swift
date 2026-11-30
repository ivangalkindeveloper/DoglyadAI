import DoglyadAIUI
import SwiftUI

struct HistoryEmptyView: DViewProtocol {
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject var theme: DTheme

    init() {}

    var body: some View {
        VStack(
            spacing: .zero,
        ) {
            DAssetScaleImage(
                resource: .doglyadAIMagnifier,
                widthScale: .regular,
            )

            DText(
                text: l10n[
                    .historyEmptyDescription,
                ],
            )
            .dStyle(
                font: typography.textSmall,
                color: color.grayscalePlacehold,
                alignment: .center,
            )
        }
        .padding(
            .top,
            size.screenHeight / 6,
        )
    }
}
