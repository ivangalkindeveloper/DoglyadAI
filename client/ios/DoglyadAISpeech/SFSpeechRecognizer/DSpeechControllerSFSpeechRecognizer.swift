import Combine
import Foundation
import Speech

@MainActor
public final class DSpeechControllerSFSpeechRecognizer: DSpeechControllerProtocol {
    private static let tapBufferSize: AVAudioFrameCount = 1024
    private static let finalizationTimeout: Duration = .seconds(
        3,
    )
    private let speechRecognizer: SFSpeechRecognizer?
    private let locale: Locale
    private let contextualStrings: [String]
    private let corrector: DSpeechLexiconCorrector
    private var audioEngine = AVAudioEngine()
    private let relay = DSpeechAudioRelay()
    private lazy var meter = DSpeechAudioMeter { [weak self] level in
        DispatchQueue.main.async {
            self?.audioMeter = level
        }
    }
    private var recognitionRequest: SFSpeechAudioBufferRecognitionRequest?
    private var recognitionTask: SFSpeechRecognitionTask?
    private var session = DSpeechSessionGate()
    private var finalizationTimeoutTask: Task<Void, Never>?
    private var finalizationCompletion: DSpeechCompletion = .finished
    private var isSegmentUnfinalized = false
    private var isTapInstalled = false
    private var isRunning = false
    private var finalizedText = ""
    private var lastPartial = ""
    private var finalizationContinuation: CheckedContinuation<String, Never>?
    @Published public var recordingStatus: DSpeechRecordingStatus = .stopped
    @Published public var text: String?
    @Published public var audioMeter: Float = 0.0
    @Published public private(set) var lastTranscript: DSpeechTranscript?

    public init(
        locale: Locale,
        contextualStrings: [String],
        lexiconLocalization: DSpeechLexiconLocalization,
    ) {
        speechRecognizer = SFSpeechRecognizer(
            locale: locale,
        )
        self.locale = locale
        self.contextualStrings = contextualStrings
        corrector = DSpeechLexiconCorrector(
            terms: contextualStrings,
            localization: lexiconLocalization,
        )
    }

    public static func isSupported(
        locale: Locale,
    ) -> Bool {
        guard let recognizer = SFSpeechRecognizer(
            locale: locale,
        ) else {
            return false
        }
        return recognizer.isAvailable && recognizer.supportsOnDeviceRecognition
    }

    public func start() {
        switch recordingStatus {
        case .stopped:
            break
        case .preparing, .recording, .transcribing:
            return
        }
        guard !audioEngine.isRunning else {
            return
        }

        guard let recognizer = speechRecognizer,
              recognizer.isAvailable,
              recognizer.supportsOnDeviceRecognition
        else {
            lastTranscript = DSpeechTranscript(
                rawText: "",
                correctedText: "",
                locale: locale,
                engine: .sfSpeechRecognizer,
                completion: .failed,
            )
            return
        }
        guard let sessionID = session.start() else {
            return
        }

        recordingStatus = .preparing
        text = nil
        lastTranscript = nil
        finalizedText = ""
        lastPartial = ""
        audioMeter = 0.0
        finalizationCompletion = .finished
        isSegmentUnfinalized = false

        do {
            let route = try DSpeechAudioSession.activate()
            audioEngine = AVAudioEngine()

            let (inputNode, recordingFormat) = try prepareInputNode(
                route: route,
            )
            relay.prepare(
                format: recordingFormat,
                bufferFrames: Self.tapBufferSize,
            )

            let relay = relay
            let meter = meter
            inputNode.installTap(
                onBus: 0,
                bufferSize: Self.tapBufferSize,
                format: recordingFormat,
            ) { buffer, _ in
                relay.append(
                    buffer: buffer,
                )
                meter.process(
                    buffer: buffer,
                )
            }
            isTapInstalled = true

            isRunning = true
            startTask(
                sessionID: sessionID,
            )

            audioEngine.prepare()
            try audioEngine.start()

            recordingStatus = .recording
        } catch {
            session.cancel()
            lastTranscript = DSpeechTranscript(
                rawText: text ?? "",
                correctedText: text ?? "",
                locale: locale,
                engine: .sfSpeechRecognizer,
                completion: .failed,
            )
            teardown()
        }
    }

    private func prepareInputNode(
        route: DSpeechAudioRoute,
    ) throws -> (AVAudioInputNode, AVAudioFormat) {
        let inputNode = audioEngine.inputNode

        let isVoiceProcessingEnabled = switch route {
        case .builtIn:
            true
        case .headset:
            false
        }
        try? inputNode.setVoiceProcessingEnabled(
            isVoiceProcessingEnabled,
        )

        var recordingFormat = inputNode.outputFormat(
            forBus: 0,
        )
        if !recordingFormat.isValidForCapture, inputNode.isVoiceProcessingEnabled {
            try? inputNode.setVoiceProcessingEnabled(
                false,
            )
            recordingFormat = inputNode.outputFormat(
                forBus: 0,
            )
        }
        guard recordingFormat.isValidForCapture else {
            throw DSpeechError.unavailable
        }

        return (inputNode, recordingFormat)
    }

    @discardableResult
    public func stop() async -> DSpeechTranscript? {
        await stop(
            completion: .finished,
        )
    }

    private func stop(
        completion requestedCompletion: DSpeechCompletion,
    ) async -> DSpeechTranscript? {
        guard isRunning, let sessionID = session.activeID,
              session.beginFinalization(
                  for: sessionID,
              )
        else {
            return lastTranscript
        }

        isRunning = false
        audioEngine.stop()
        if isTapInstalled {
            audioEngine.inputNode.removeTap(
                onBus: 0,
            )
            isTapInstalled = false
        }
        relay.detach()
        meter.reset()
        recordingStatus = .stopped

        let result = await finalize()
        guard session.finish(
            for: sessionID,
        ) else {
            return nil
        }

        teardown()
        let correctedText = corrector.correct(
            text: result,
        )
        text = correctedText.isEmpty ? nil : correctedText

        let completion: DSpeechCompletion = switch requestedCompletion {
        case .finished:
            switch finalizationCompletion {
            case .finished:
                isSegmentUnfinalized ? .interrupted : .finished
            case .timedOut, .interrupted, .cancelled, .failed:
                finalizationCompletion
            }
        case .timedOut, .interrupted, .cancelled, .failed:
            requestedCompletion
        }
        let transcript = DSpeechTranscript(
            rawText: result,
            correctedText: correctedText,
            locale: locale,
            engine: .sfSpeechRecognizer,
            completion: completion,
        )
        lastTranscript = transcript
        return transcript
    }

    @discardableResult
    public func cancel() -> DSpeechTranscript? {
        guard session.cancel() != nil else {
            return lastTranscript
        }

        finalizationCompletion = .cancelled
        finishFinalization(
            with: nil,
        )
        let rawText = text ?? combine(
            base: finalizedText,
            addition: lastPartial,
        )
        let correctedText = corrector.correct(
            text: rawText,
        )
        teardown()
        text = correctedText.isEmpty ? nil : correctedText

        let transcript = DSpeechTranscript(
            rawText: rawText,
            correctedText: correctedText,
            locale: locale,
            engine: .sfSpeechRecognizer,
            completion: .cancelled,
        )
        lastTranscript = transcript
        return transcript
    }

    private func finalize() async -> String {
        guard let request = recognitionRequest, recognitionTask != nil else {
            finalizationCompletion = .interrupted
            return combine(
                base: finalizedText,
                addition: lastPartial,
            )
        }

        request.endAudio()

        let segment = await withCheckedContinuation { (continuation: CheckedContinuation<String, Never>) in
            finalizationContinuation = continuation
            finalizationTimeoutTask = Task { [weak self] in
                try? await Task.sleep(
                    for: Self.finalizationTimeout,
                )
                guard !Task.isCancelled else {
                    return
                }
                self?.finalizationCompletion = .timedOut
                self?.finishFinalization(
                    with: nil,
                )
            }
        }
        finalizationTimeoutTask?.cancel()
        finalizationTimeoutTask = nil

        return combine(
            base: finalizedText,
            addition: segment,
        )
    }

    private func finishFinalization(
        with segment: String?,
    ) {
        guard let continuation = finalizationContinuation else {
            return
        }

        finalizationContinuation = nil
        continuation.resume(
            returning: segment ?? lastPartial,
        )
    }

    private func teardown() {
        isRunning = false
        audioEngine.stop()
        if isTapInstalled {
            audioEngine.inputNode.removeTap(
                onBus: 0,
            )
            isTapInstalled = false
        }
        recognitionTask?.cancel()
        recognitionTask = nil
        recognitionRequest = nil
        finalizationTimeoutTask?.cancel()
        finalizationTimeoutTask = nil
        relay.reset()
        audioMeter = 0.0
        recordingStatus = .stopped
        DSpeechAudioSession.deactivate()
    }

    private func startTask(
        sessionID: UUID,
    ) {
        guard session.acceptsResult(
            for: sessionID,
        ) else {
            return
        }
        guard let recognizer = speechRecognizer,
              recognizer.isAvailable,
              recognizer.supportsOnDeviceRecognition
        else {
            Task { [weak self] in
                _ = await self?.stop(
                    completion: .failed,
                )
            }
            return
        }

        let request = SFSpeechAudioBufferRecognitionRequest()
        request.shouldReportPartialResults = true
        request.requiresOnDeviceRecognition = true
        request.addsPunctuation = true
        request.taskHint = .dictation
        request.contextualStrings = contextualStrings
        recognitionRequest = request
        lastPartial = ""

        recognitionTask = recognizer.recognitionTask(
            with: request,
        ) { [weak self] result, error in
            Task { @MainActor in
                self?.handleResult(
                    result: result,
                    error: error,
                    request: request,
                    sessionID: sessionID,
                )
            }
        }

        relay.attach(
            newRequest: request,
        )
    }

    private func handleResult(
        result: SFSpeechRecognitionResult?,
        error: (any Error)?,
        request: SFSpeechAudioBufferRecognitionRequest,
        sessionID: UUID,
    ) {
        guard session.acceptsResult(
            for: sessionID,
        ), request === recognitionRequest else {
            return
        }

        if let result {
            let segment = result.bestTranscription.formattedString
            lastPartial = segment
            if isRunning {
                text = combine(
                    base: finalizedText,
                    addition: segment,
                )
            }
            guard result.isFinal else {
                return
            }

            guard isRunning else {
                finishFinalization(
                    with: segment,
                )
                return
            }

            commitCurrentSegment(
                segment: segment,
            )
            startTask(
                sessionID: sessionID,
            )
            return
        }

        guard error != nil else {
            return
        }

        guard isRunning else {
            finalizationCompletion = .interrupted
            finishFinalization(
                with: nil,
            )
            return
        }

        isSegmentUnfinalized = true
        commitCurrentSegment(
            segment: lastPartial,
        )
        startTask(
            sessionID: sessionID,
        )
    }

    private func commitCurrentSegment(
        segment: String,
    ) {
        relay.detach()
        recognitionRequest?.endAudio()
        recognitionTask = nil
        recognitionRequest = nil

        finalizedText = combine(
            base: finalizedText,
            addition: segment,
        )
        lastPartial = ""
        text = finalizedText
    }

    private func combine(
        base: String,
        addition: String,
    ) -> String {
        let trimmed = addition.trimmingCharacters(
            in: .whitespacesAndNewlines,
        )
        guard !trimmed.isEmpty else {
            return base
        }
        guard !base.isEmpty else {
            return trimmed
        }

        return base + " " + trimmed
    }
}
