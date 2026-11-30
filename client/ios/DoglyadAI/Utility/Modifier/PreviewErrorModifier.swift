#if DEBUG
    import DoglyadAIUI
    import SwiftUI

    struct PreviewErrorModifier: ViewModifier {
        @EnvironmentObject private var messager: DMessager
        @EnvironmentObject private var container: DependencyContainer
        private let isPresented: Bool
        private let description: String?

        init(
            isPresented: Bool,
            description: String?,
        ) {
            self.isPresented = isPresented
            self.description = description
        }

        func body(
            content: Content,
        ) -> some View {
            content
                .task(
                    id: isPresented,
                ) {
                    guard isPresented else {
                        return
                    }

                    do {
                        try await Task.sleep(
                            for: .seconds(
                                1,
                            ),
                        )
                    } catch {
                        return
                    }
                    if let description {
                        messager.show(
                            type: .error,
                            title: container.l10n[
                                .errorUnknownTitle,
                            ],
                            description: LocalizedStringResource(
                                stringLiteral: description,
                            ),
                        )
                    } else {
                        messager.showUnknownError(
                            l10n: container.l10n,
                        )
                    }
                }
        }
    }
#endif
