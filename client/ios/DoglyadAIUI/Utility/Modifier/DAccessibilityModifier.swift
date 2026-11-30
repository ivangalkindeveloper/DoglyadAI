import SwiftUI

struct DAccessibilityModifier: ViewModifier {
    private let element: AccessibilityChildBehavior?
    private let identifier: String?
    private var traits: AccessibilityTraits?

    init(
        element: AccessibilityChildBehavior?,
        identifier: String?,
        traits: AccessibilityTraits? = nil,
    ) {
        self.element = element
        self.identifier = identifier
        self.traits = traits
    }

    func body(
        content: Content,
    ) -> some View {
        content
            .ifLet(
                value: element,
            ) { view, behavior in
                view.accessibilityElement(
                    children: behavior,
                )
            }
            .ifLet(
                value: identifier,
            ) { view, identifier in
                view.accessibilityIdentifier(
                    identifier,
                )
            }
            .ifLet(
                value: traits,
            ) { view, traits in
                view.accessibilityAddTraits(
                    traits,
                )
            }
    }
}
