import SwiftUI

struct DScreenBodyView<Content: View>: View {
    private let toolbarHeight: CGFloat
    private let bottomHeight: CGFloat
    private let onTap: (() -> Void)?
    private let content: (CGFloat, CGFloat) -> Content

    init(
        toolbarHeight: CGFloat,
        bottomHeight: CGFloat,
        onTap: (() -> Void)?,
        content: @escaping (CGFloat, CGFloat) -> Content,
    ) {
        self.toolbarHeight = toolbarHeight
        self.bottomHeight = bottomHeight
        self.onTap = onTap
        self.content = content
    }

    var body: some View {
        content(
            toolbarHeight,
            bottomHeight,
        )
        .frame(
            maxWidth: .infinity,
            maxHeight: .infinity,
        )
        .onTapGesture {
            onTap?()
        }
    }
}
