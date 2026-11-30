import DoglyadAIUI
import SwiftUI
import UIKit

struct ExpandableContentButtonView: DViewProtocol {
    @EnvironmentObject private var l10n: L10N
    @EnvironmentObject var theme: DTheme
    @Binding private var isExpanded: Bool
    private let isShowingExpandedContent: Bool
    private let isDisabled: Bool

    init(
        isExpanded: Binding<Bool>,
        isShowingExpandedContent: Bool,
        isDisabled: Bool,
    ) {
        _isExpanded = isExpanded
        self.isShowingExpandedContent = isShowingExpandedContent
        self.isDisabled = isDisabled
    }

    var body: some View {
        DTextButton(
            action: {
                withAnimation(
                    theme.animation,
                ) {
                    isExpanded.toggle()
                }
            },
            content: {
                DText(
                    text: l10n[
                        isShowingExpandedContent ? .buttonCollapse : .buttonExpand,
                    ],
                )
                .dStyle(
                    font: typography.linkSmall,
                    color: color.primaryDefault,
                )
            },
            isDisabled: isDisabled,
        )
    }
}
