import DoglyadAIUI
import SwiftUI

struct SelectDateOfBirthBottomSheetView: DViewProtocol {
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject var theme: DTheme
    @StateObject private var viewModel: SelectDateOfBirthViewModel

    init(
        viewModel: @autoclosure @escaping () -> SelectDateOfBirthViewModel,
    ) {
        _viewModel = StateObject(
            wrappedValue: viewModel(),
        )
    }

    var body: some View {
        DBottomSheet(
            title: l10n[
                .selectDateOfBirthTitle,
            ],
            fraction: 0.5,
        ) { toolbarHeight, _ in
            VStack(
                spacing: .zero,
            ) {
                DDatePicker(
                    title: l10n[
                        .selectDateOfBirthTitle,
                    ],
                    in: viewModel.fromDate ... viewModel.toDate,
                    selection: Binding(
                        get: {
                            viewModel.state.date
                        },
                        set: viewModel.onDateChanged,
                    ),
                )
                .labelsHidden()
                .datePickerStyle(
                    .wheel,
                )
                .colorScheme(
                    .light,
                )
                .padding(
                    .bottom,
                    size.s16,
                )

                Spacer()
            }
            .padding(
                size.s16,
            )
            .padding(
                .top,
                toolbarHeight,
            )
        } bottom: {
            DButton(
                title: l10n[
                    .buttonSelect,
                ],
                action: viewModel.onTapSelect,
            )
            .dStyle(
                type: .primaryButton,
            )
            .padding(
                .horizontal,
                size.s16,
            )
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
