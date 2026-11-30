#if DEBUG
    import Combine
    import DoglyadAIUI
    import Router
    import SwiftUI

    struct SelectUltrasoundExaminationTypePreviewView: View {
        @EnvironmentObject private var container: DependencyContainer
        @EnvironmentObject private var router: DRouter
        private let state: any SelectUltrasoundExaminationTypeStateProtocol
        private let isRecentSectionVisible: Bool

        init(
            state: any SelectUltrasoundExaminationTypeStateProtocol,
            isRecentSectionVisible: Bool = true,
        ) {
            self.state = state
            self.isRecentSectionVisible = isRecentSectionVisible
        }

        var body: some View {
            let model = SelectUltrasoundExaminationTypeViewModel(
                container: container,
                router: router,
                getSubscriptionStatus: {
                    ModulePreviewFactory.subscription
                },
                observeSubscriptionStatus: { _ in
                    AnyCancellable {}
                },
                onSubscriptionStatusUpdated: { _ in },
                getSettingsAI: {
                    container.initialSettingsAI
                },
                onRefreshSubscriptionStatus: {},
                arguments: SelectUltrasoundExaminationTypeArguments(
                    currentValue: isRecentSectionVisible ? ModulePreviewFactory.examinationType : nil,
                    onSelected: { _ in },
                ),
            )

            let recentTypeIds: [String] = isRecentSectionVisible
                ? [ModulePreviewFactory.examinationType.id] + Array(
                    container.ultrasoundExaminationTypesById.keys.sorted().filter {
                        $0 != ModulePreviewFactory.examinationType.id
                    }.prefix(
                        UltrasoundExaminationRecentTypes.maximumCount - 1,
                    ),
                )
                : []

            model.preparePreview(
                state: state.copyWith(
                    recentTypeIds: recentTypeIds,
                    currentValue: .some(
                        model.state.currentValue,
                    ),
                ),
            )
            return ModuleBottomSheetPreviewView {
                SelectUltrasoundExaminationTypeBottomSheetView(
                    viewModel: model,
                )
            }
            .id(
                ObjectIdentifier(
                    state,
                ),
            )
        }
    }
#endif
