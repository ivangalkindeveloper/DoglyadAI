import DoglyadAIUI
import SwiftUI

struct NeuralModelCardView: DViewProtocol {
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject var theme: DTheme
    private let modelTitle: String
    private let availableRequestCount: Int?
    private let onTap: () -> Void
    private var isDisabled: Bool = false

    init(
        modelTitle: String,
        availableRequestCount: Int?,
        onTap: @escaping () -> Void,
        isDisabled: Bool = false,
    ) {
        self.modelTitle = modelTitle
        self.availableRequestCount = availableRequestCount
        self.onTap = onTap
        self.isDisabled = isDisabled
    }

    var body: some View {
        VStack(
            alignment: .leading,
            spacing: .zero,
        ) {
            DText(
                text: l10n[
                    .neuralModelCardTitleLabel,
                ],
            )
            .dStyle(
                font: typography.textSmall,
                color: color.grayscalePlacehold,
            )
            .padding(
                .horizontal,
                size.s8,
            )
            .padding(
                .bottom,
                size.s8,
            )

            DCard(
                action: onTap,
                content: {
                    VStack(
                        alignment: .leading,
                        spacing: size.s4,
                    ) {
                        NeuralModelValueRowView(
                            title: l10n[
                                .settingsAICardModelLabel,
                            ],
                            value: modelTitle,
                        )

                        if let availableRequestCount {
                            NeuralModelValueRowView(
                                title: l10n[
                                    .neuralModelCardAvailableRequestsLabel,
                                ],
                                value: "\(availableRequestCount)",
                            )
                        }
                    }
                    .frame(
                        maxWidth: .infinity,
                        alignment: .leading,
                    )
                },
                isDisabled: isDisabled,
            )
        }
    }
}
