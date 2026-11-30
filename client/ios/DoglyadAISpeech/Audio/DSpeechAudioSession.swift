import AVFoundation
import Foundation

enum DSpeechAudioSession {
    @discardableResult
    static func activate() throws -> DSpeechAudioRoute {
        let session = AVAudioSession.sharedInstance()

        var options: AVAudioSession.CategoryOptions = [
            .duckOthers,
            .allowBluetoothHFP,

            .defaultToSpeaker,
        ]
        if #available(iOS 26.0, *) {
            options.insert(
                .bluetoothHighQualityRecording,
            )
        }

        try session.setCategory(
            .playAndRecord,
            mode: .default,
            options: options,
        )
        try session.setActive(
            true,
            options: .notifyOthersOnDeactivation,
        )

        try? session.setPrefersNoInterruptionsFromSystemAlerts(
            true,
        )

        return currentRoute
    }

    static func deactivate() {
        let session = AVAudioSession.sharedInstance()
        try? session.setPrefersNoInterruptionsFromSystemAlerts(
            false,
        )
        try? session.setActive(
            false,
            options: .notifyOthersOnDeactivation,
        )
    }

    private static var currentRoute: DSpeechAudioRoute {
        let inputs = AVAudioSession.sharedInstance().currentRoute.inputs
        let isBuiltIn = inputs.allSatisfy {
            $0.portType == .builtInMic
        }

        return isBuiltIn ? .builtIn : .headset
    }
}

extension AVAudioFormat {
    var isValidForCapture: Bool {
        sampleRate > 0 && channelCount > 0
    }
}
