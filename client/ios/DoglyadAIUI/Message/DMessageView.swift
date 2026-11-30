import SwiftUI
internal import SwiftMessages

struct DMessageModifier: ViewModifier {
    @EnvironmentObject private var theme: DTheme
    @StateObject private var messager = DMessager()
    private var isPersistent = false

    init(
        messager: @autoclosure @escaping () -> DMessager = DMessager(),
        isPersistent: Bool = false,
    ) {
        _messager = StateObject(
            wrappedValue: messager(),
        )
        self.isPersistent = isPersistent
    }

    func body(
        content: Content,
    ) -> some View {
        var configuration = SwiftMessages.Config()
        if isPersistent {
            configuration.duration = .forever

            configuration.presentationContext = .window(
                windowLevel: .alert,
            )
        }

        configuration.eventListeners.append { event in
            switch event {
            case let .didShow(
                view,
            ):
                view.accessibilityIdentifier = "message.presented"
            case let .willShow(
                view,
            ), let .willHide(
                view,
            ), let .didHide(
                view,
            ):
                view.accessibilityIdentifier = nil
            }
        }

        return content
            .swiftMessage(
                message: $messager.message,
                config: configuration,
            ) { message in
                DMessageCard(
                    type: message.type,
                    title: message.title,
                    description: message.description,
                    accessibilityIdentifier: "message.\(message.type)",
                )

                .environmentObject(
                    theme,
                )
                .padding(
                    .top,
                    theme.size.s4,
                )
                .padding(
                    .horizontal,
                    theme.size.s16,
                )
            }
            .environmentObject(
                messager,
            )
    }
}
