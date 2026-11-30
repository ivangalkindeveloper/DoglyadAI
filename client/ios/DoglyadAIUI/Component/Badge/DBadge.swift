import SwiftUI

public struct DBadge<Content: View>: DViewProtocol {
    @EnvironmentObject public var theme: DTheme
    private let badges: [DBadgeData]
    private let content: () -> Content
    private let accessibilityElement: AccessibilityChildBehavior?
    private let accessibilityIdentifier: String?

    public init(
        title: LocalizedStringResource,
        isVisible: Bool = true,
        isShimmering: Bool = false,
        @ViewBuilder content: @escaping () -> Content,
        accessibilityElement: AccessibilityChildBehavior? = nil,
        accessibilityIdentifier: String? = nil,
    ) {
        badges = [
            DBadgeData(
                title: title,
                isVisible: isVisible,
                isShimmering: isShimmering,
            ),
        ]

        self.content = content
        self.accessibilityElement = accessibilityElement
        self.accessibilityIdentifier = accessibilityIdentifier
    }

    public init(
        badges: [DBadgeData],
        @ViewBuilder content: @escaping () -> Content,
        accessibilityElement: AccessibilityChildBehavior? = nil,
        accessibilityIdentifier: String? = nil,
    ) {
        self.badges = badges
        self.content = content
        self.accessibilityElement = accessibilityElement
        self.accessibilityIdentifier = accessibilityIdentifier
    }

    public var body: some View {
        Group {
            content()
                .overlay(
                    alignment: .topTrailing,
                ) {
                    if !visibleBadges.isEmpty {
                        HStack(
                            spacing: size.s4,
                        ) {
                            ForEach(
                                visibleBadges.indices,
                                id: \.self,
                            ) { index in
                                let badge = visibleBadges[
                                    index,
                                ]

                                DBadgeDataView(
                                    badge: badge,
                                )
                                .if(
                                    badge.isShimmering,
                                ) {
                                    $0.dShimmer()
                                }
                            }
                        }
                        .offset(
                            x: size.s10,
                            y: -size.s10,
                        )
                    }
                }
        }
        .modifier(
            DAccessibilityModifier(
                element: accessibilityElement,
                identifier: accessibilityIdentifier,
            ),
        )
    }

    private var visibleBadges: [DBadgeData] {
        badges.filter(
            \.isVisible,
        )
    }
}

#Preview {
    DScreen { _, _ in
        VStack(
            spacing: 32,
        ) {
            DBadge(
                title: "New",
            ) {
                DCard(
                    action: {},
                ) {
                    HStack {
                        DText(
                            text: "Card with badge",
                        )
                        .dStyle()

                        Spacer()
                    }
                }
            }

            DBadge(
                title: "Pro",
                isShimmering: true,
            ) {
                DCard(
                    action: {},
                ) {
                    HStack {
                        DText(
                            text: "Shimmering pro badge",
                        )
                        .dStyle()

                        Spacer()
                    }
                }
            }

            DBadge(
                title: "Long badge title",
            ) {
                DText(
                    text: "Badge grows to the left",
                )
                .dStyle()
            }

            DBadge(
                badges: [
                    DBadgeData(
                        title: "Pro",
                        isShimmering: true,
                    ),
                    DBadgeData(
                        title: "Coming soon",
                    ),
                ],
            ) {
                DText(
                    text: "Card with multiple badges",
                )
                .dStyle()
            }
        }
        .padding()
    }
    .dThemeWrapper()
}
