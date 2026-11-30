import Combine
import Foundation

@MainActor
public protocol DSpeechControllerProtocol: ObservableObject
    where ObjectWillChangePublisher == ObservableObjectPublisher
{
    var recordingStatus: DSpeechRecordingStatus {
        get
    }
    var text: String? {
        get
    }
    var audioMeter: Float {
        get
    }
    var lastTranscript: DSpeechTranscript? {
        get
    }
    var modelPreparationStatus: DSpeechModelPreparationStatus {
        get
    }

    var isTranscriptionRetryAvailable: Bool {
        get
    }

    func prepareModel()

    func start()

    @discardableResult
    func stop() async -> DSpeechTranscript?

    @discardableResult
    func cancel() -> DSpeechTranscript?
}

public extension DSpeechControllerProtocol {
    var isTranscriptionRetryAvailable: Bool {
        false
    }

    var modelPreparationStatus: DSpeechModelPreparationStatus {
        .ready
    }

    func prepareModel() {}
}
