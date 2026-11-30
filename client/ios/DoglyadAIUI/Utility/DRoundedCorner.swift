import SwiftUI

public struct DRoundedCorner: Shape {
    private var radius: CGFloat = .infinity
    private var corners: UIRectCorner = .allCorners

    public init(
        radius: CGFloat,
        corners: UIRectCorner,
    ) {
        self.radius = radius
        self.corners = corners
    }

    public func path(
        in rect: CGRect,
    ) -> Path {
        let path = UIBezierPath(
            roundedRect: rect,
            byRoundingCorners: corners,
            cornerRadii: CGSize(
                width: radius,
                height: radius,
            ),
        )
        return Path(
            path.cgPath,
        )
    }
}
