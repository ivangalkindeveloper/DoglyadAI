import DoglyadAIUI
import Foundation
import SwiftUI

struct PermissionBottomSheetView: DViewProtocol {
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject var theme: DTheme
    @StateObject private var viewModel: PermissionViewModel

    init(
        viewModel: @autoclosure @escaping () -> PermissionViewModel,
    ) {
        _viewModel = StateObject(
            wrappedValue: viewModel(),
        )
    }

    var body: some View {
        DInfoBottomSheet(
            fraction: 0.5,
            title: viewModel.title,
            image: .doglyadAIQuestion,
            description: viewModel.description,
            buttonTitle: l10n[
                .buttonOpenSettings,
            ],
            onTap: viewModel.onTapOpenSettings,
        )
        .onAppear(
            perform: viewModel.onAppear,
        )
        .environmentObject(
            viewModel,
        )
        .onDisappear(
            perform: viewModel.onDisappear,
        )
    }
}
