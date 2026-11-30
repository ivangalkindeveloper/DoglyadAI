import DoglyadAIUI
import SwiftUI

struct ShareEmailButtonView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject private var viewModel: ShareViewModel
    private let isProcessing: Bool

    init(
        isProcessing: Bool,
    ) {
        self.isProcessing = isProcessing
    }

    var body: some View {
        switch viewModel.subscriptionAvailability(
            of: .sendingReportByEmail,
        ) {
        case .available, .offered:
            DListButton(
                icon: .mail,
                title: l10n[
                    .buttonShareEmail,
                ],
                action: viewModel.onTapEmail,
                isDisabled: isProcessing,
                accessibilityIdentifier: "share.email",
            )
            .paidBadge(
                availability: viewModel.subscriptionAvailability(
                    of: .sendingReportByEmail,
                ),
            ).transition(
                .opacity,
            )
        case .unavailable: EmptyView()
        }
    }
}
