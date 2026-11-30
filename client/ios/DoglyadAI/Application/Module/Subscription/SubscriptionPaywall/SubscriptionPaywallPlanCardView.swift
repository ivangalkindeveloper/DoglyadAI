import DoglyadAIUI
import SwiftUI

struct SubscriptionPaywallPlanCardView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    @EnvironmentObject private var viewModel: SubscriptionPaywallViewModel
    private let state: SubscriptionPaywallContentState
    private let plan: SubscriptionPlan

    init(
        state: SubscriptionPaywallContentState,
        plan: SubscriptionPlan,
    ) {
        self.state = state
        self.plan = plan
    }

    var body: some View {
        let isSelected = state.selectedPlanID == plan.id

        DTextButton(
            action: {
                viewModel.onTapPlan(
                    plan: plan,
                )
            },
            content: {
                HStack(
                    spacing: size.s8,
                ) {
                    DCheck(
                        isChecked: isSelected,
                    )

                    VStack(
                        alignment: .leading,
                        spacing: size.s2,
                    ) {
                        DText(
                            text: plan.title,
                        )
                        .dStyle(
                            font: typography.linkSmall,
                        )

                        HStack(
                            alignment: .firstTextBaseline,
                            spacing: size.s4,
                        ) {
                            if let oldPrice = plan.oldPrice {
                                DText(
                                    text: oldPrice,
                                )
                                .dStyle(
                                    font: typography.textXSmall,
                                    color: color.grayscaleLabel,
                                )
                                .dDiagonalStrikethrough(
                                    color: color.dangerDefault,
                                )
                            }

                            DText(
                                text: plan.price,
                            )
                            .dStyle(
                                font: typography.textXSmall,
                                color: color.grayscaleLabel,
                            )
                        }
                    }
                    .frame(
                        maxWidth: .infinity,
                        alignment: .leading,
                    )
                }
                .padding(
                    size.s8,
                )
                .background(
                    DCardBackground(
                        cornerRadius: size.s64,
                        color: color.grayscaleBackground,
                        borderColor: isSelected ? color.primaryDefault : .clear,
                        lineWidth: size.s1,
                    ),
                )
            },
            isDisabled:
            viewModel.isProcessing,
            accessibilityIdentifier: "paywall.plan.\(plan.id)",
            accessibilityTraits: isSelected ? .isSelected : [],
        )
    }
}
