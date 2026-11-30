import DoglyadAIUI
import SwiftUI

struct PhotoViewControlsView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject private var viewModel: PhotoViewViewModel

    init() {}

    var body: some View {
        VStack(
            spacing: size.s8,
        ) {
            DText(
                text: l10n.resource(
                    key: .photoViewPageLabel,
                    values: [
                        .current: String(
                            viewModel.state.currentPage,
                        ),
                        .total: String(
                            viewModel.state.photos.count,
                        ),
                    ],
                ),
            )
            .dStyle(
                font: typography.textSmall,
                alignment: .center,
            )

            switch viewModel.remarkPoints(
                for: viewModel.state.selectedPhotoID,
            ).isEmpty {
            case false:
                HStack(
                    spacing: size.s16,
                ) {
                    DText(
                        text: l10n[
                            .photoViewShowRemarksLabel,
                        ],
                    ).dStyle(
                        font: typography.textSmall,
                    )

                    DToggle(
                        title: l10n[
                            .photoViewShowRemarksLabel,
                        ],
                        value: Binding(
                            get: {
                                viewModel.state.isRemarksVisible
                            },
                            set: viewModel.setRemarksVisibility,
                        ),
                        accessibilityIdentifier: "photoView.remarksVisible",
                    )
                    .labelsHidden()
                }
            case true: EmptyView()
            }
        }
        .padding(
            size.s16,
        )
        .background(
            DCardBackground(
                cornerRadius: size.cardCornerRadius,
                material: .ultraThinMaterial,
            ),
        )
    }
}
