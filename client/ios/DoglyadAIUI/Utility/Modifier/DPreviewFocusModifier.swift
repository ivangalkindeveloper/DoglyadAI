#if DEBUG
    import SwiftUI

    public struct DPreviewFocusModifier: ViewModifier {
        private let value: String

        public init(
            value: some Hashable,
        ) {
            self.value = String(
                reflecting: value,
            )
        }

        public func body(
            content: Content,
        ) -> some View {
            content.environment(
                \.dPreviewFocusedField,
                value,
            )
        }
    }

    public extension EnvironmentValues {
        @Entry var dPreviewFocusedField: String? = nil
    }
#endif
