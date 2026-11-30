import DoglyadAIUI
import SwiftUI

struct ScanCameraFrameView: DViewProtocol {
    @EnvironmentObject var theme: DTheme
    private let onFrameChanged: (CGRect) -> Void

    init(
        onFrameChanged: @escaping (CGRect) -> Void,
    ) {
        self.onFrameChanged = onFrameChanged
    }

    var body: some View {
        DCaptureFrame()
            .onGeometryChange(
                for: CGRect.self,
            ) { proxy in
                proxy.frame(
                    in: .global,
                )
            } action: { frame in
                onFrameChanged(
                    frame,
                )
            }
            .aspectRatio(
                3.0 / 2.0,
                contentMode: .fit,
            )
            .frame(
                maxWidth: .infinity,
            )
    }
}
