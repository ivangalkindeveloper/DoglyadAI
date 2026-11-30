import DoglyadAIUI
import SwiftUI

struct LegalUpdateScreenView: DViewProtocol {
    @EnvironmentObject private var l10n: L10N
    @Environment(
        \.locale,
    ) private var locale
    @EnvironmentObject var theme: DTheme
    @StateObject private var viewModel: LegalUpdateViewModel

    init(
        viewModel: @autoclosure @escaping () -> LegalUpdateViewModel,
    ) {
        _viewModel = StateObject(
            wrappedValue: viewModel(),
        )
    }

    var body: some View {
        DScreen(
            title: l10n[
                .legalUpdateTitle,
            ],
            content: { toolbarHeight, bottomHeight in
                VStack(
                    alignment: .leading,
                    spacing: size.s16,
                ) {
                    Spacer()

                    DAssetScaleImage(
                        resource: .doglyadAIQuiet,
                        widthScale: .regular,
                    )
                    .frame(
                        maxWidth: .infinity,
                        maxHeight: .infinity,
                        alignment: .center,
                    )
                    .padding(
                        size.s16,
                    )

                    Spacer()

                    DText(
                        text: l10n[
                            .legalUpdateDescription,
                        ],
                    )
                    .dStyle(
                        font: typography.textMedium,
                    )

                    HStack(
                        alignment: .center,
                    ) {
                        DCheckbox(
                            isChecked: Binding(
                                get: {
                                    viewModel.isLegalAccepted
                                },
                                set: viewModel.onLegalAcceptedChanged,
                            ),
                            accessibilityIdentifier: "legalUpdate.acceptLegal",
                        )

                        .padding(
                            .trailing,
                            size.s8,
                        )

                        DText(
                            text: viewModel.legalAttributedText(
                                theme: theme,
                                locale: locale,
                            ),
                        )
                        .multilineTextAlignment(
                            .leading,
                        )
                        .tint(
                            color.grayscaleHeader,
                        )
                        .environment(
                            \.openURL,
                            OpenURLAction { url in
                                viewModel.onLegalAttributedEnvironment(
                                    url: url,
                                )
                            },
                        )
                    }
                    .frame(
                        maxWidth: .infinity,
                        alignment: .leading,
                    )
                    .padding(
                        .top,
                        size.s8,
                    )
                    .padding(
                        .horizontal,
                        size.s16,
                    )
                }
                .padding(
                    .top,
                    toolbarHeight,
                )
                .padding(
                    size.s16,
                )
                .padding(
                    .bottom,
                    bottomHeight,
                )
            },
            bottom: {
                DButton(
                    title: l10n[
                        .buttonAccept,
                    ],
                    action: viewModel.onTapAccept,
                    isDisabled: !viewModel.isLegalAccepted,
                    accessibilityIdentifier: "legalUpdate.accept",
                )
                .dStyle(
                    type: .primaryButton,
                )

                .padding(
                    size.s16,
                )
            },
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
