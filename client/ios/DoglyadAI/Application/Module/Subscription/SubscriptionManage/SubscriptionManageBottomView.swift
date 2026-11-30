import DoglyadAIUI
import SwiftUI

struct SubscriptionManageBottomView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject private var viewModel: SubscriptionManageViewModel

    init() {}

    var body: some View {
        switch viewModel.state {
        case _ as SubscriptionManageErrorState:
            DButton(
                title: l10n[
                    .buttonRetry,
                ],
                action: viewModel.onTapRetry,
            )
            .dStyle(
                type: .primaryButton,
            )
            .padding(
                size.s16,
            )
        default: EmptyView()
        }
    }
}
