import DoglyadAIUI
import Foundation
import SwiftUI

struct SelectNeuralModelBottomSheetView: DViewProtocol {
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject var theme: DTheme
    @StateObject private var viewModel: SelectNeuralModelViewModel

    init(
        viewModel: @autoclosure @escaping () -> SelectNeuralModelViewModel,
    ) {
        _viewModel = StateObject(
            wrappedValue: viewModel(),
        )
    }

    var body: some View {
        DBottomSheet(
            title: l10n[
                .selectNeuralModelTitle,
            ],
            fraction: 0.8,
        ) { toolbarHeight, bottomHeight in
            DScrollVStack(
                alignment: .center,
                spacing: .zero,
                padding: EdgeInsets(
                    top: toolbarHeight + size.s16,
                    leading: size.s16,
                    bottom: size.s16 + bottomHeight,
                    trailing: size.s16,
                ),
            ) {
                Group {
                    ForEach(
                        viewModel.models,
                    ) { model in
                        DBadge(
                            badges: [
                                DBadgeData(
                                    title: l10n[
                                        .subscriptionProLabel,
                                    ],
                                    isVisible: viewModel.isProBadgeVisible(
                                        for: model,
                                    ),
                                    isShimmering: true,
                                ),
                                DBadgeData(
                                    title: l10n[
                                        .neuralModelComingSoonLabel,
                                    ],
                                    isVisible: viewModel.isComingSoonBadgeVisible(
                                        for: model,
                                    ),
                                ),
                            ],
                        ) {
                            DListButtonCard(
                                title: LocalizedStringResource(
                                    stringLiteral: model.title,
                                ),
                                description: l10n.resource(
                                    key: .neuralModelDetailsDescription,
                                    values: [
                                        .id: model.id,
                                        .format: model.format,
                                        .contextLabel: l10n.text(
                                            key: .neuralModelContextLengthDescription,
                                        ),
                                        .contextLength: String(
                                            model.contextLength,
                                        ),
                                        .description: model.description,
                                    ],
                                ),
                                action: {
                                    viewModel.onModelTap(
                                        model: model,
                                    )
                                },
                                isSelected: viewModel.isSelected(
                                    model: model,
                                ),
                                isDisabled:
                                !viewModel.isSelectionEnabled(
                                    for: model,
                                ),
                            )
                        }
                    }
                    .padding(
                        .bottom,
                        size.s8,
                    )
                }
            }
        }
        bottom: {
            DText(
                text: l10n[
                    .neuralModelAddingDescription,
                ],
            )
            .dStyle(
                font: typography.textSmall,
                color: color.grayscalePlacehold,
                alignment: .center,
            )
            .padding(
                .top,
                size.s16,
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
