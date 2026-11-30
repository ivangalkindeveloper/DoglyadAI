import DoglyadAIUI
import SwiftUI

struct SelectTranscriberBottomSheetView: DViewProtocol {
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject var theme: DTheme
    @StateObject private var viewModel: SelectTranscriberViewModel

    init(
        viewModel: @autoclosure @escaping () -> SelectTranscriberViewModel,
    ) {
        _viewModel = StateObject(
            wrappedValue: viewModel(),
        )
    }

    var body: some View {
        DBottomSheet(
            title: l10n[
                .selectTranscriberTitle,
            ],
            fraction: 0.8,
        ) { toolbarHeight, bottomHeight in
            DScrollVStack(
                spacing: size.s8,
                padding: EdgeInsets(
                    top: toolbarHeight + size.s16,
                    leading: size.s16,
                    bottom: size.s16 + bottomHeight,
                    trailing: size.s16,
                ),
            ) {
                ForEach(
                    viewModel.state.options,
                    id: \.self,
                ) { option in
                    DListButtonCard(
                        title: l10n[
                            option.titleKey,
                        ],
                        description: l10n[
                            option.descriptionKey,
                        ],
                        action: {
                            viewModel.onSelect(
                                type: option,
                            )
                        },
                        isSelected: viewModel.currentValue == option,
                    )
                }
            }
        }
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
