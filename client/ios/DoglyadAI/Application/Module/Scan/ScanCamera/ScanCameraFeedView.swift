import DoglyadAICamera
import DoglyadAIUI
import SwiftUI

struct ScanCameraFeedView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    @EnvironmentObject private var viewModel: ScanCameraViewModel

    init() {}

    var body: some View {
        Group {
            switch viewModel.state {
            case _ as ScanCameraPreparationLoadingState:
                color.grayscaleBackground
                    .dShimmer(
                        cornerRadius: .zero,
                    )
                    .transition(
                        .opacity,
                    )
            default:
                DCameraView(
                    controller: viewModel.cameraController,
                )
                .onGeometryChange(
                    for: CGRect.self,
                ) { proxy in
                    proxy.frame(
                        in: .global,
                    )
                } action: { frame in
                    viewModel.updatePreviewFrame(
                        frame: frame,
                    )
                }
                .transition(
                    .opacity,
                )
            }
        }
        .ignoresSafeArea()
    }
}
