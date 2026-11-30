import DoglyadAIUI
import SwiftUI
import UIKit

struct ExpandableContentTapView<Content: View>: View {
    private let content: Content
    private let onTapContent: (() -> Void)?
    private let isDisabled: Bool

    init(
        content: Content,
        onTapContent: (() -> Void)?,
        isDisabled: Bool,
    ) {
        self.content = content
        self.onTapContent = onTapContent
        self.isDisabled = isDisabled
    }

    var body: some View {
        if let onTapContent {
            DTextButton(
                action: onTapContent,
                content: {
                    ExpandableContentAlignedView(
                        content: content,
                    )
                },
                isDisabled: isDisabled,
            )
        } else {
            ExpandableContentAlignedView(
                content: content,
            )
        }
    }
}
