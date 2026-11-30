import SwiftUI

struct DBadgeDataView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let badge: DBadgeData

    init(
        badge: DBadgeData,
    ) {
        self.badge = badge
    }

    var body: some View {
        Text(
            badge.title,
        )
        .font(
            typography.linkXSmall,
        )
        .foregroundStyle(
            color.grayscaleBackground,
        )
        .lineLimit(
            1,
        )
        .fixedSize(
            horizontal: true,
            vertical: false,
        )
        .padding(
            .horizontal,
            size.s8,
        )
        .padding(
            .vertical,
            size.s2,
        )
        .background(
            Capsule()
                .fill(
                    color.gradientPrimary,
                ),
        )
    }
}
