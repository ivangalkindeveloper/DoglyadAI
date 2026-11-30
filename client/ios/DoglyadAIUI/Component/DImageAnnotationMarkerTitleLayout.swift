import SwiftUI

struct DImageAnnotationMarkerTitleLayout: Layout {
    private let maximumWidth: CGFloat

    init(
        maximumWidth: CGFloat,
    ) {
        self.maximumWidth = maximumWidth
    }

    func sizeThatFits(
        proposal _: ProposedViewSize,
        subviews: Subviews,
        cache _: inout (),
    ) -> CGSize {
        subviews[
            0,
        ].sizeThatFits(
            ProposedViewSize(
                width: maximumWidth,
                height: nil,
            ),
        )
    }

    func placeSubviews(
        in bounds: CGRect,
        proposal _: ProposedViewSize,
        subviews: Subviews,
        cache _: inout (),
    ) {
        subviews[
            0,
        ].place(
            at: bounds.origin,
            proposal: ProposedViewSize(
                width: maximumWidth,
                height: nil,
            ),
        )
    }
}
