import DoglyadAIUI
import SwiftUI

struct RequestLimitExceededBottomSheetView: DViewProtocol {
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject var theme: DTheme
    @StateObject private var viewModel: RequestLimitExceededViewModel

    init(
        viewModel: @autoclosure @escaping () -> RequestLimitExceededViewModel,
    ) {
        _viewModel = StateObject(
            wrappedValue: viewModel(),
        )
    }

    var body: some View {
        DInfoBottomSheet(
            fraction: 0.5,
            title: l10n[
                .requestLimitExceededTitle,
            ],
            image: .stars,
            description: l10n[
                .requestLimitExceededDescription,
            ],
            buttonTitle: l10n[
                .buttonSubscriptionManage,
            ],
            onTap: viewModel.onTapUpgrade,
        )
        .environmentObject(
            viewModel,
        )
        .onAppear(
            perform: viewModel.onAppear,
        )
        .onDisappear(
            perform: viewModel.onDisappear,
        )
    }
}
