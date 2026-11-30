import DoglyadAINeuralModel
import Router

final class ScanSpeechArguments: RouteArgumentsProtocol {
    let examinationType: UltrasoundExaminationType
    let onConfirm: (([DNeuralUltrasoundVoiceFieldProposal]) -> Bool)?

    init(
        examinationType: UltrasoundExaminationType,
        onConfirm: (([DNeuralUltrasoundVoiceFieldProposal]) -> Bool)?,
    ) {
        self.examinationType = examinationType
        self.onConfirm = onConfirm
    }
}
