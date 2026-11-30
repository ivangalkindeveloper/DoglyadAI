import SwiftUI

struct DButtonModifier: ViewModifier {
    private let type: DButtonStyleType

    init(
        type: DButtonStyleType,
    ) {
        self.type = type
    }

    func body(
        content: Content,
    ) -> some View {
        content
            .buttonStyle(
                DButtonStyle(
                    type: type,
                ),
            )
    }
}
