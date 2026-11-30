import DoglyadAIUI
import SwiftUI

struct PatientConsentBottomSheetView: DViewProtocol {
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject var theme: DTheme
    @StateObject private var viewModel: PatientConsentViewModel

    init(
        viewModel: @autoclosure @escaping () -> PatientConsentViewModel,
    ) {
        _viewModel = StateObject(
            wrappedValue: viewModel(),
        )
    }

    var body: some View {
        DInfoBottomSheet(
            fraction: 0.6,
            title: l10n[
                .patientConsentTitle,
            ],
            image: .doglyadAIQuestion,
            description: l10n[
                .patientConsentDescription,
            ],
            content: {
                PatientConsentCheckboxView()
            },
            buttonTitle: l10n[
                .buttonConfirm,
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
