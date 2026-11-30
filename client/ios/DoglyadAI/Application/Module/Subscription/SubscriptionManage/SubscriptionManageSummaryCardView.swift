import DoglyadAIUI
import SwiftUI

struct SubscriptionManageSummaryCardView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject private var viewModel: SubscriptionManageViewModel
    private let state: SubscriptionManageActiveState

    init(
        state: SubscriptionManageActiveState,
    ) {
        self.state = state
    }

    var body: some View {
        VStack(
            alignment: .leading,
            spacing: size.s8,
        ) {
            HStack {
                DText(
                    text: state.tier.title,
                ).dStyle(
                    font: typography.displayMediumBold,
                    color: viewModel.summaryTextColor(
                        type: state.tier.id,
                        theme: theme,
                    ),
                ).dShimmer(
                    isShimmering: viewModel.summaryTitleShimmering(
                        type: state.tier.id,
                    ),
                    isContentMasked: true,
                )

                Spacer(
                    minLength: size.s8,
                )

                DText(
                    text: l10n[
                        .subscriptionManageActiveLabel,
                    ],
                ).dStyle(
                    font: typography.linkXSmall,
                    color: color.successDefaultStrong,
                )
                .padding(
                    .horizontal,
                    size.s12,
                ).padding(
                    .vertical,
                    size.s4,
                )
                .background(
                    DCardBackground(
                        cornerRadius: size.s24,
                        color: color.successBackgroundStrong,
                    ),
                )
            }

            VStack(
                alignment: .leading,
                spacing: size.s4,
            ) {
                if let title = state.planTitle {
                    DText(
                        text: title,
                    ).dStyle(
                        font: typography.textSmall,
                        color: viewModel.summarySecondaryTextColor(
                            type: state.tier.id,
                            theme: theme,
                        ),
                    )
                }

                if let expiration = viewModel.expirationDescription(
                    status: state.status,
                ) {
                    DText(
                        text: expiration,
                    ).dStyle(
                        font: typography.textSmall,
                        color: viewModel.summaryTextColor(
                            type: state.tier.id,
                            theme: theme,
                        ),
                    )
                }
            }

            VStack(
                alignment: .leading,
                spacing: size.s8,
            ) {
                ForEach(
                    state.tier.features.indices,
                    id: \.self,
                ) { index in
                    HStack(
                        alignment: .top,
                        spacing: size.s8,
                    ) {
                        DIcon(
                            resource: .check,
                            color: viewModel.summaryFeatureIconColor(
                                type: state.tier.id,
                                theme: theme,
                            ),
                        )

                        DText(
                            text: state.tier.features[
                                index,
                            ],
                        ).dStyle(
                            font: typography.textSmall,
                            color: viewModel.summaryTextColor(
                                type: state.tier.id,
                                theme: theme,
                            ),
                        ).fixedSize(
                            horizontal: false,
                            vertical: true,
                        )
                    }
                }
            }

            HStack(
                alignment: .top,
                spacing: size.s8,
            ) {
                DIcon(
                    resource: .refresh,
                    color: viewModel.summarySecondaryTextColor(
                        type: state.tier.id,
                        theme: theme,
                    ),
                )

                DText(
                    text: state.status.isAutoRenewing ? l10n[
                        .subscriptionManageAutoRenewOnDescription,
                    ] : l10n[
                        .subscriptionManageAutoRenewOffDescription,
                    ],
                )
                .dStyle(
                    font: typography.textXSmall,
                    color: viewModel.summarySecondaryTextColor(
                        type: state.tier.id,
                        theme: theme,
                    ),
                )
            }
        }
        .frame(
            maxWidth: .infinity,
            alignment: .leading,
        )
        .padding(
            size.s20,
        )
        .background {
            DCardBackground(
                cornerRadius: size.s24,
                color: color.grayscaleBackground,
                gradient: viewModel.summaryBackgroundGradient(
                    type: state.tier.id,
                    theme: theme,
                ),
            )
        }
    }
}
