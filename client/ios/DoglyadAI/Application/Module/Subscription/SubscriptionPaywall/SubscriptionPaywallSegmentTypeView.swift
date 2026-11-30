import DoglyadAIUI
import SwiftUI

struct SubscriptionPaywallSegmentTypeView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    @EnvironmentObject private var viewModel: SubscriptionPaywallViewModel
    private let state: SubscriptionPaywallContentState

    init(
        state: SubscriptionPaywallContentState,
    ) {
        self.state = state
    }

    var body: some View {
        DSegment(
            currentValue: state.selectedType,
            items: state.tiers.map { tier in
                DSegmentItem(
                    value: tier.id,
                    title: LocalizedStringResource(
                        "\(tier.title)",
                    ),
                ) {
                    viewModel.onSelectType(
                        type: tier.id,
                    )
                }
            },
            isDisabled:
            viewModel.isProcessing,
        )
        .padding(
            size.s4,
        )
        .background(
            DCardBackground(
                cornerRadius: size.s64,
                color: color.grayscaleInput,
            ),
        )
        .padding(
            .bottom,
            size.s8,
        )
    }
}
