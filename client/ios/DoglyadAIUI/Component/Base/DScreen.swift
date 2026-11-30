import SwiftUI

public struct DScreen<
    Leading: View,
    Title: View,
    Trailing: View,
    ToolbarContent: View,
    Content: View,
    Bottom: View,
    KeyboardToolbar: View,
>: DViewProtocol {
    @EnvironmentObject public var theme: DTheme
    @State private var toolbarHeight: CGFloat = 0
    @State private var bottomHeight: CGFloat = 0
    private let title: LocalizedStringResource?
    private let subTitle: String?
    private let backgroundColor: Color?
    private let onTapBack: (() -> Void)?
    private let leading: Leading
    private let titleContent: Title
    private let trailing: Trailing
    private let toolbarContent: ToolbarContent
    private let onTapBody: (() -> Void)?
    private let content: (CGFloat, CGFloat) -> Content
    private let bottom: Bottom?
    private let keyboardToolbar: KeyboardToolbar
    private let accessibilityElement: AccessibilityChildBehavior?
    private let accessibilityIdentifier: String?

    public init(
        title: LocalizedStringResource? = nil,
        subTitle: String? = nil,
        backgroundColor: Color? = nil,
        onTapBack: (() -> Void)? = nil,
        @ViewBuilder leading: @escaping (() -> Leading) = {
            EmptyView()
        },
        @ViewBuilder titleContent: @escaping (() -> Title) = {
            EmptyView()
        },
        @ViewBuilder trailing: @escaping (() -> Trailing) = {
            EmptyView()
        },
        @ViewBuilder toolbarContent: @escaping (() -> ToolbarContent) = {
            EmptyView()
        },
        onTapBody: (() -> Void)? = nil,
        @ViewBuilder content: @escaping (CGFloat, CGFloat) -> Content,
        accessibilityElement: AccessibilityChildBehavior? = nil,
        accessibilityIdentifier: String? = nil,
    ) where Bottom == EmptyView, KeyboardToolbar == EmptyView {
        self.title = title
        self.subTitle = subTitle
        self.backgroundColor = backgroundColor

        self.onTapBack = onTapBack
        self.leading = leading()
        self.titleContent = titleContent()
        self.trailing = trailing()
        self.toolbarContent = toolbarContent()
        self.onTapBody = onTapBody
        self.content = content
        bottom = nil
        keyboardToolbar = EmptyView()
        self.accessibilityElement = accessibilityElement
        self.accessibilityIdentifier = accessibilityIdentifier
    }

    public init(
        title: LocalizedStringResource? = nil,
        subTitle: String? = nil,
        backgroundColor: Color? = nil,
        onTapBack: (() -> Void)? = nil,
        @ViewBuilder leading: @escaping (() -> Leading) = {
            EmptyView()
        },
        @ViewBuilder titleContent: @escaping (() -> Title) = {
            EmptyView()
        },
        @ViewBuilder trailing: @escaping (() -> Trailing) = {
            EmptyView()
        },
        @ViewBuilder toolbarContent: @escaping (() -> ToolbarContent) = {
            EmptyView()
        },
        onTapBody: (() -> Void)? = nil,
        @ViewBuilder content: @escaping (CGFloat, CGFloat) -> Content,
        @ViewBuilder bottom: () -> Bottom?,
        accessibilityElement: AccessibilityChildBehavior? = nil,
        accessibilityIdentifier: String? = nil,
    ) where KeyboardToolbar == EmptyView {
        self.title = title
        self.subTitle = subTitle
        self.backgroundColor = backgroundColor

        self.onTapBack = onTapBack
        self.leading = leading()
        self.titleContent = titleContent()
        self.trailing = trailing()
        self.toolbarContent = toolbarContent()
        self.onTapBody = onTapBody
        self.content = content
        self.bottom = bottom()
        keyboardToolbar = EmptyView()
        self.accessibilityElement = accessibilityElement
        self.accessibilityIdentifier = accessibilityIdentifier
    }

    public init(
        title: LocalizedStringResource? = nil,
        subTitle: String? = nil,
        backgroundColor: Color? = nil,
        onTapBack: (() -> Void)? = nil,
        @ViewBuilder leading: @escaping (() -> Leading) = {
            EmptyView()
        },
        @ViewBuilder titleContent: @escaping (() -> Title) = {
            EmptyView()
        },
        @ViewBuilder trailing: @escaping (() -> Trailing) = {
            EmptyView()
        },
        @ViewBuilder toolbarContent: @escaping (() -> ToolbarContent) = {
            EmptyView()
        },
        onTapBody: (() -> Void)? = nil,
        @ViewBuilder content: @escaping (CGFloat, CGFloat) -> Content,
        @ViewBuilder keyboardToolbar: @escaping () -> KeyboardToolbar,
        accessibilityElement: AccessibilityChildBehavior? = nil,
        accessibilityIdentifier: String? = nil,
    ) where Bottom == EmptyView {
        self.title = title
        self.subTitle = subTitle
        self.backgroundColor = backgroundColor

        self.onTapBack = onTapBack
        self.leading = leading()
        self.titleContent = titleContent()
        self.trailing = trailing()
        self.toolbarContent = toolbarContent()
        self.onTapBody = onTapBody
        self.content = content
        bottom = nil
        self.keyboardToolbar = keyboardToolbar()
        self.accessibilityElement = accessibilityElement
        self.accessibilityIdentifier = accessibilityIdentifier
    }

    public init(
        title: LocalizedStringResource? = nil,
        subTitle: String? = nil,
        backgroundColor: Color? = nil,
        onTapBack: (() -> Void)? = nil,
        @ViewBuilder leading: @escaping (() -> Leading) = {
            EmptyView()
        },
        @ViewBuilder titleContent: @escaping (() -> Title) = {
            EmptyView()
        },
        @ViewBuilder trailing: @escaping (() -> Trailing) = {
            EmptyView()
        },
        @ViewBuilder toolbarContent: @escaping (() -> ToolbarContent) = {
            EmptyView()
        },
        onTapBody: (() -> Void)? = nil,
        @ViewBuilder content: @escaping (CGFloat, CGFloat) -> Content,
        @ViewBuilder bottom: () -> Bottom?,
        @ViewBuilder keyboardToolbar: @escaping () -> KeyboardToolbar,
        accessibilityElement: AccessibilityChildBehavior? = nil,
        accessibilityIdentifier: String? = nil,
    ) {
        self.title = title
        self.subTitle = subTitle
        self.backgroundColor = backgroundColor

        self.onTapBack = onTapBack
        self.leading = leading()
        self.titleContent = titleContent()
        self.trailing = trailing()
        self.toolbarContent = toolbarContent()
        self.onTapBody = onTapBody
        self.content = content
        self.bottom = bottom()
        self.keyboardToolbar = keyboardToolbar()
        self.accessibilityElement = accessibilityElement
        self.accessibilityIdentifier = accessibilityIdentifier
    }

    public var body: some View {
        Group {
            ZStack(
                alignment: .bottom,
            ) {
                GeometryReader { proxy in
                    let safeAreaInsetTop = proxy.safeAreaInsets.top
                    let safeAreaInsetBottom = proxy.safeAreaInsets.bottom

                    ZStack(
                        alignment: .top,
                    ) {
                        DScreenBodyView(
                            toolbarHeight: toolbarHeight - safeAreaInsetTop,
                            bottomHeight: bottom == nil ? 0 : max(
                                0,
                                bottomHeight - safeAreaInsetBottom,
                            ),
                            onTap: onTapBody,
                            content: content,
                        )

                        VStack(
                            spacing: .zero,
                        ) {
                            Spacer()
                            if let bottom {
                                bottom
                                    .padding(
                                        .vertical,
                                        size.adaptiveCornerRadius / 6,
                                    )
                                    .frame(
                                        maxWidth: .infinity,
                                    )
                                    .safeAreaPadding(
                                        .bottom,
                                    )
                                    .background(
                                        Rectangle()
                                            .fill(
                                                .ultraThinMaterial,
                                            )
                                            .clipShape(
                                                DRoundedCorner(
                                                    radius: size.adaptiveCornerRadius,
                                                    corners: [.topLeft, .topRight],
                                                ),
                                            ),
                                    )
                                    .overlay {
                                        GeometryReader { proxy in
                                            Color.clear
                                                .preference(
                                                    key: BottomHeightPreferenceKey.self,
                                                    value: proxy.size.height,
                                                )
                                        }
                                    }
                                    .transition(
                                        .move(
                                            edge: .bottom,
                                        ),
                                    )
                            }
                        }
                        .edgesIgnoringSafeArea(
                            .bottom,
                        )
                        .onPreferenceChange(
                            BottomHeightPreferenceKey.self,
                        ) { value in
                            guard bottomHeight != value else {
                                return
                            }
                            bottomHeight = value
                        }

                        if isShowsToolbar {
                            DScreenToolbarView(
                                safeAreaInsetTop: safeAreaInsetTop,
                                leadingView: DScreenLeadingView(
                                    onTapBack: onTapBack,
                                    content: leading,
                                ),
                                titleView: DScreenTitleView(
                                    title: title,
                                    subTitle: subTitle,
                                    content: titleContent,
                                ),
                                trailingView: DScreenTrailingView(
                                    content: trailing,
                                ),
                                toolbarContent: toolbarContent,
                            )
                            .onPreferenceChange(
                                DScreenToolbarHeightPreferenceKey.self,
                            ) { value in
                                guard toolbarHeight != value else {
                                    return
                                }
                                toolbarHeight = value
                            }
                            .onChange(
                                of: isShowsToolbar,
                            ) { _, value in
                                if !value {
                                    toolbarHeight = 0
                                }
                            }
                            .ignoresSafeArea(
                                .container,
                                edges: [.top],
                            )
                        }
                    }
                    .background(
                        backgroundColor ?? color.grayscaleBackgroundWeak,
                    )
                    .frame(
                        maxWidth: .infinity,
                        maxHeight: .infinity,
                    )
                    .background(
                        DInteractivePopGestureView(),
                    )
                    .toolbar(
                        .hidden,
                        for: .navigationBar,
                    )
                    .toolbarBackground(
                        .hidden,
                        for: .navigationBar,
                    )
                }
                .ignoresSafeArea(
                    .keyboard,
                )

                keyboardToolbar
            }
        }
        .modifier(
            DAccessibilityModifier(
                element: accessibilityElement,
                identifier: accessibilityIdentifier,
            ),
        )
    }

    private var isShowsToolbar: Bool {
        title != nil
            || subTitle != nil
            || onTapBack != nil
            || !(leading is EmptyView)
            || !(titleContent is EmptyView)
            || !(trailing is EmptyView)
            || !(toolbarContent is EmptyView)
    }
}

#Preview(
    "With toolbar",
) {
    DScreen(
        title: "Screen Title",
        subTitle: "Subtitle",
        onTapBack: {
            print(
                "Back",
            )
        },
        trailing: {
            DButton(
                image: .alertInfo,
                action: {
                    print(
                        "Info",
                    )
                },
            )
            .dStyle(
                type: .circle,
            )
        },
    ) { toolbarHeight, _ in
        ScrollView {
            VStack(
                spacing: 16,
            ) {
                ForEach(
                    0 ..< 10,
                    id: \.self,
                ) { index in
                    DText(
                        text: "Item \(index)",
                    )
                    .dStyle()
                    .frame(
                        maxWidth: .infinity,
                    )
                    .padding()
                }
            }
            .padding(
                .top,
                toolbarHeight,
            )
        }
    }
    .dThemeWrapper()
}

#Preview(
    "Without toolbar",
) {
    DScreen { _, _ in
        VStack {
            DText(
                text: "Content without toolbar",
            )
            .dStyle()
        }
    }
    .dThemeWrapper()
}
