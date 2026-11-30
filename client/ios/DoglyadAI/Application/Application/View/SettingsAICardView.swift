import DoglyadAIUI
import SwiftUI

struct SettingsAICardView: DViewProtocol {
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject var theme: DTheme
    private let settings: SettingsAI
    private let onTap: () -> Void
    private var isDisabled: Bool = false

    init(
        settings: SettingsAI,
        onTap: @escaping () -> Void,
        isDisabled: Bool = false,
    ) {
        self.settings = settings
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
                    .settingsAICardTitleLabel,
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
                        SettingsAIMarkdownRowView(
                            isMarkdown: .constant(
                                settings.isMarkdown,
                            ),
                            isDisabled: isDisabled,
                        )

                        NeuralModelValueRowView(
                            title: l10n[
                                .settingsAICardTemperatureLabel,
                            ],
                            value: String(
                                format: "%.2f",
                                settings.temperature ?? 0,
                            ),
                        )

                        NeuralModelValueRowView(
                            title: l10n[
                                .settingsAICardMaxTokensLabel,
                            ],
                            value: "\(settings.maxTokens ?? 0)",
                        )
                    }
                    .frame(
                        maxWidth: .infinity,
                        alignment: .leading,
                    )
                },
                isDisabled: isDisabled,
            )
        }
        .padding(
            .bottom,
            size.s16,
        )
    }
}
