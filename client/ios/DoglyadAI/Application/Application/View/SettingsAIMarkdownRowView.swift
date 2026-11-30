import DoglyadAIUI
import SwiftUI

struct SettingsAIMarkdownRowView: DViewProtocol {
    @EnvironmentObject private var l10n: L10N
    private static let switchNativeHeight: CGFloat = 31
    private static let switchNativeWidth: CGFloat = 51
    @EnvironmentObject var theme: DTheme
    @Binding private var isMarkdown: Bool
    private var isDisabled: Bool = false

    init(
        isMarkdown: Binding<Bool>,
        isDisabled: Bool = false,
    ) {
        _isMarkdown = isMarkdown
        self.isDisabled = isDisabled
    }

    private var switchScale: CGFloat {
        size.s12 / Self.switchNativeHeight
    }

    var body: some View {
        HStack(
            alignment: .center,
            spacing: size.s8,
        ) {
            DText(
                text: l10n[
                    .settingsAICardMarkdownLabel,
                ],
            )
            .dStyle(
                font: typography.textXSmall,
                color: color.grayscalePlacehold,
            )

            DToggle(
                title: "",
                value: $isMarkdown,
                isDisabled: isDisabled,
            )
            .labelsHidden()
            .toggleStyle(
                .switch,
            )
            .scaleEffect(
                switchScale,
            )
            .frame(
                width: Self.switchNativeWidth * switchScale,
                height: size.s12,
            )
            .allowsHitTesting(
                false,
            )
        }
    }
}
