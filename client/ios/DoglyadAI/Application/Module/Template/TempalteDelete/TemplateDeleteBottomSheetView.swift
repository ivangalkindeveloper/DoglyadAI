import DoglyadAIUI
import SwiftUI

struct TemplateDeleteBottomSheetView: DViewProtocol {
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject var theme: DTheme
    @StateObject private var viewModel: TemplateDeleteViewModel

    init(
        viewModel: @autoclosure @escaping () -> TemplateDeleteViewModel,
    ) {
        _viewModel = StateObject(
            wrappedValue: viewModel(),
        )
    }

    var body: some View {
        DInfoBottomSheet(
            fraction: 0.5,
            title: l10n[
                .templateDeleteTitle,
            ],
            image: .doglyadAIQuestion,
            description: l10n[
                .templateDeleteDescription,
            ],
            buttonTitle: l10n[
                .buttonDelete,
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
