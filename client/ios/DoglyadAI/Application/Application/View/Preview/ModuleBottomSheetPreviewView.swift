#if DEBUG
    import DoglyadAIUI
    import SwiftUI

    struct ModuleBottomSheetPreviewView<Content: View>: DViewProtocol {
        @EnvironmentObject var theme: DTheme
        @Environment(
            \.isPreviewScrollEnd,
        ) private var isPreviewScrollEnd
        @State private var isPresented = true
        private let content: Content

        init(
            @ViewBuilder content: () -> Content,
        ) {
            self.content = content()
        }

        var body: some View {
            DCardBackground(
                cornerRadius: .zero,
                color: color.grayscaleBackground,
            )
            .ignoresSafeArea()
            .sheet(
                isPresented: $isPresented,
            ) {
                #if DOGLYAD_REGRESSION

                    content
                        .overlay(
                            alignment: .topLeading,
                        ) {
                            if isPreviewScrollEnd {
                                PreviewScrollEndView()
                                    .frame(
                                        width: 1,
                                        height: 1,
                                    )
                                    .allowsHitTesting(
                                        false,
                                    )
                            }
                        }
                        .accessibilityElement(
                            children: .contain,
                        )
                        .accessibilityIdentifier(
                            "regression.\(UserDefaults.standard.string(forKey: "regressionPreview") ?? "unknown")",
                        )
                #else
                    content
                        .overlay(
                            alignment: .topLeading,
                        ) {
                            if isPreviewScrollEnd {
                                PreviewScrollEndView()
                                    .frame(
                                        width: 1,
                                        height: 1,
                                    )
                                    .allowsHitTesting(
                                        false,
                                    )
                            }
                        }
                #endif
            }
        }
    }
#endif
