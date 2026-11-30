import DoglyadAIUI
import SwiftUI

struct StorageClearAllBottomSheetView: DViewProtocol {
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject var theme: DTheme
    @StateObject private var viewModel: StorageClearAllViewModel

    init(
        viewModel: @autoclosure @escaping () -> StorageClearAllViewModel,
    ) {
        _viewModel = StateObject(
            wrappedValue: viewModel(),
        )
    }

    var body: some View {
        DInfoBottomSheet(
            fraction: 0.5,
            title: l10n[
                .storageClearAllWarningTitle,
            ],
            image: .doglyadAIQuestion,
            description: l10n[
                .storageClearAllWarningDescription,
            ],
            buttonTitle: l10n[
                .buttonClearAll,
            ],
            onTap: viewModel.onTapConfirm,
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
