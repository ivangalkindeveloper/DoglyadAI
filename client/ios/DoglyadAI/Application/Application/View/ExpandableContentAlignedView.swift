import DoglyadAIUI
import SwiftUI
import UIKit

struct ExpandableContentAlignedView<Content: View>: View {
    private let content: Content

    init(
        content: Content,
    ) {
        self.content = content
    }

    var body: some View {
        content
            .frame(
                maxWidth: .infinity,
                alignment: .leading,
            )
            .contentShape(
                Rectangle(),
            )
    }
}
