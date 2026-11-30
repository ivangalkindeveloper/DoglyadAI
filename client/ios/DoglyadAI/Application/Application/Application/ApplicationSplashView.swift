import DoglyadAIUI
import SwiftUI

struct ApplicationSplashView: DViewProtocol {
    @EnvironmentObject var theme: DTheme

    init() {}

    var body: some View {
        DAssetImage(
            resource: .splash,
            contentMode: .fill,
        ).ignoresSafeArea()
            .accessibilityElement(
                children: .ignore,
            )
            .accessibilityIdentifier(
                "application.splash",
            )
    }
}
