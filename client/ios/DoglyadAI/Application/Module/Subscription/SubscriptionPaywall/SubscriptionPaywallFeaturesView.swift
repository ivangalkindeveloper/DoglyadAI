import DoglyadAIUI
import SwiftUI

struct SubscriptionPaywallFeaturesView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let state: SubscriptionPaywallContentState

    init(
        state: SubscriptionPaywallContentState,
    ) {
        self.state = state
    }

    var body: some View {
        let features = state.selectedTier?.features ?? []

        VStack(
            alignment: .leading,
            spacing: size.s10,
        ) {
            ForEach(
                features.indices,
                id: \.self,
            ) { index in
                HStack(
                    alignment: .top,
                    spacing: size.s8,
                ) {
                    DIcon(
                        resource: .check,
                        color: color.successDefault,
                    )

                    DText(
                        text: features[
                            index,
                        ],
                    )
                    .dStyle(
                        font: typography.textSmall,
                    )
                    .fixedSize(
                        horizontal: false,
                        vertical: true,
                    )
                }
            }
        }
        .padding(
            .bottom,
            size.s8,
        )
        .frame(
            maxWidth: .infinity,
            alignment: .leading,
        )
    }
}
