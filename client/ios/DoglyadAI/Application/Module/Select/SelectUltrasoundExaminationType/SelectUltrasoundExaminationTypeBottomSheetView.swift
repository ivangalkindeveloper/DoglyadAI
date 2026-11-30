import DoglyadAIUI
import Foundation
import SwiftUI

struct SelectUltrasoundExaminationTypeBottomSheetView: DViewProtocol {
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject var theme: DTheme
    @StateObject private var viewModel: SelectUltrasoundExaminationTypeViewModel

    init(
        viewModel: @autoclosure @escaping () -> SelectUltrasoundExaminationTypeViewModel,
    ) {
        _viewModel = StateObject(
            wrappedValue: viewModel(),
        )
    }

    var body: some View {
        DBottomSheet(
            title: l10n[
                .ultrasoundExaminationTypeTitle,
            ],
            fraction: 0.8,
        ) { toolbarHeight, bottomHeight in
            ScrollView(
                showsIndicators: false,
            ) {
                LazyVStack(
                    alignment: .leading,
                    spacing: .zero,
                    pinnedViews: [.sectionHeaders],
                ) {
                    ForEach(
                        viewModel.sections,
                    ) { section in
                        Section {
                            ForEach(
                                section.items,
                            ) { item in
                                DListButtonCard(
                                    title: item.type.localizedTitle,
                                    action: {
                                        viewModel.onTypeTap(
                                            type: item.type,
                                        )
                                    },
                                    isSelected: viewModel.isSelected(
                                        type: item.type,
                                    ),
                                    accessibilityIdentifier: "examinationType.\(item.type.id)",
                                )

                                .padding(
                                    .bottom,
                                    size.s4,
                                )
                            }
                        } header: {
                            SectionHeaderView(
                                title: section.title,
                            )
                        } footer: {
                            Color.clear
                                .frame(
                                    height: size.s12,
                                )
                        }
                    }
                }
                .padding(
                    .top,
                    size.s16,
                )
                .padding(
                    .horizontal,
                    size.s16,
                )
                .padding(
                    .bottom,
                    bottomHeight + size.s16,
                )
            }
            .contentMargins(
                .top,
                toolbarHeight,
                for: .scrollContent,
            )
        }
        bottom: {
            DText(
                text: l10n[
                    .ultrasoundExaminationTypeAddingDescription,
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
