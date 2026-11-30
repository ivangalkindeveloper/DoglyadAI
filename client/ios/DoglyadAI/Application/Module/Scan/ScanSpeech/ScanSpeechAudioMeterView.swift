import DoglyadAIUI
import SwiftUI

struct ScanSpeechAudioMeterView: View {
    @EnvironmentObject private var viewModel: ScanSpeechViewModel

    init() {}

    var body: some View {
        DAudioMeter(
            level: viewModel.speechController?.audioMeter ?? 0,
        )
    }
}
