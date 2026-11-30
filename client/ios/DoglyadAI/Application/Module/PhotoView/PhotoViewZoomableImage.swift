import DoglyadAIUI
import SwiftUI

struct PhotoViewZoomableImage: DViewProtocol {
    @EnvironmentObject private var viewModel: PhotoViewViewModel
    @EnvironmentObject var theme: DTheme
    private let photoId: UUID
    private let image: UIImage
    private let isSelected: Bool
    private let contentInsets: EdgeInsets
    @State private var transform = PhotoViewImageTransform()
    @GestureState private var gestureValue: SimultaneousGesture<MagnifyGesture, DragGesture>.Value?

    init(
        photoId: UUID,
        image: UIImage,
        isSelected: Bool,
        contentInsets: EdgeInsets,
    ) {
        self.photoId = photoId
        self.image = image
        self.isSelected = isSelected
        self.contentInsets = contentInsets
    }

    var body: some View {
        GeometryReader { proxy in
            let imageSize = viewModel.fittedImageSize(
                image: image,
                contentInsets: contentInsets,
                in: proxy.size,
            )
            let center = CGPoint(
                x: (proxy.size.width + contentInsets.leading - contentInsets.trailing) / 2,
                y: (proxy.size.height + contentInsets.top - contentInsets.bottom) / 2,
            )
            let displayed = viewModel.transformed(
                transform: transform,
                by: gestureValue,
                imageSize: imageSize,
                viewport: proxy.size,
                center: center,
            )

            ZStack {
                Color.clear
                Image(
                    uiImage: image,
                )
                .resizable()
                .accessibilityIdentifier(
                    "photoView.image.\(photoId).offset.\(Int(displayed.offset.width)).\(Int(displayed.offset.height)).scale.\(Int(displayed.scale * 100))",
                )
                .scaledToFit()
                .frame(
                    width: imageSize.width * displayed.scale,
                    height: imageSize.height * displayed.scale,
                )
                .clipShape(
                    RoundedRectangle(
                        cornerRadius: size.cardCornerRadius,
                    ),
                )
                .position(
                    x: center.x + displayed.offset.width,
                    y: center.y + displayed.offset.height,
                )

                switch viewModel.state.isRemarksVisible {
                case true:
                    ForEach(
                        viewModel.remarkPoints(
                            for: photoId,
                        ),
                    ) { point in
                        DImageAnnotationMarker(
                            title: point.title,
                            onTap: {
                                viewModel.onTapRemark(
                                    point: point,
                                )
                            },
                            accessibilityIdentifier: "photoView.remark.\(point.id)",
                        )

                        .position(
                            displayed.position(
                                normalizedPoint: CGPoint(
                                    x: point.x,
                                    y: point.y,
                                ),
                                imageSize: imageSize,
                                center: center,
                            ),
                        )
                    }
                case false: EmptyView()
                }
            }
            .frame(
                width: proxy.size.width,
                height: proxy.size.height,
            )
            .clipped()
            .contentShape(
                Rectangle(),
            )
            .highPriorityGesture(
                MagnifyGesture()
                    .simultaneously(
                        with: DragGesture(
                            minimumDistance: transform.scale > 1 ? 10 : .greatestFiniteMagnitude,
                        ),
                    )
                    .updating(
                        $gestureValue,
                    ) { value, state, _ in
                        state = value
                    }
                    .onEnded { value in
                        transform = viewModel.transformed(
                            transform: transform,
                            by: value,
                            imageSize: imageSize,
                            viewport: proxy.size,
                            center: center,
                        )
                    },
            )
            .simultaneousGesture(
                SpatialTapGesture(
                    count: 2,
                )
                .onEnded { value in
                    withAnimation(
                        .easeInOut(
                            duration: 0.25,
                        ),
                    ) {
                        transform = viewModel.onDoubleTapPhoto(
                            transform: transform,
                            location: value.location,
                            imageSize: imageSize,
                            viewport: proxy.size,
                            center: center,
                        )
                    }
                },
            )
            .onChange(
                of: proxy.size,
            ) { _, _ in
                transform = PhotoViewImageTransform()
            }
        }
        .ignoresSafeArea(
            .container,
        )
        .onChange(
            of: isSelected,
        ) { _, _ in
            transform = PhotoViewImageTransform()
        }
    }
}
