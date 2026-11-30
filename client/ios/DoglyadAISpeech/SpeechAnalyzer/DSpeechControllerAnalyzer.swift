import AVFoundation
import Combine
import Foundation
import Speech

@available(iOS 26.0, *)
@MainActor
public final class DSpeechControllerAnalyzer: DSpeechControllerProtocol {
    private static let tapBufferSize: AVAudioFrameCount = 1024
    private static let finalizationTimeout: Duration = .seconds(
        3,
    )
    private let locale: Locale
    private let contextualStrings: [String]
    private let corrector: DSpeechLexiconCorrector
    private var audioEngine = AVAudioEngine()
    private let converter = DSpeechBufferConverter()
    private lazy var meter = DSpeechAudioMeter { [weak self] level in
        DispatchQueue.main.async {
            self?.audioMeter = level
        }
    }
    private var analyzer: SpeechAnalyzer?
    private var transcriber: DictationTranscriber?
    private var inputBuilder: AsyncStream<AnalyzerInput>.Continuation?
    private var recognizerTask: Task<Void, Never>?
    private var startTask: Task<Void, Never>?
    private var finalizationTask: Task<Void, Never>?
    private var timeoutTask: Task<Void, Never>?
    private var finalizationContinuation: CheckedContinuation<Void, Never>?
    private var session = DSpeechSessionGate()
    private var isTapInstalled = false
    private var isTimedOut = false
    private var isRecognizerFailed = false
    private var finalizedText = AttributedString()
    @Published public var recordingStatus: DSpeechRecordingStatus = .stopped
    @Published public var text: String?
    @Published public var audioMeter: Float = 0.0
    @Published public private(set) var lastTranscript: DSpeechTranscript?

    public init(
        locale: Locale,
        contextualStrings: [String],
        lexiconLocalization: DSpeechLexiconLocalization,
    ) {
        self.locale = locale
        self.contextualStrings = contextualStrings
        corrector = DSpeechLexiconCorrector(
            terms: contextualStrings,
            localization: lexiconLocalization,
        )
    }

    public static func isSupported(
        locale: Locale,
    ) async -> Bool {
        await DictationTranscriber.supportedLocale(
            equivalentTo: locale,
        ) != nil
    }

    public func start() {
        switch recordingStatus {
        case .stopped:
            break
        case .preparing, .recording, .transcribing:
            return
        }
        guard let sessionID = session.start() else {
            return
        }

        recordingStatus = .preparing
        text = nil
        lastTranscript = nil
        audioMeter = 0.0
        finalizedText = AttributedString()
        isTimedOut = false
        isRecognizerFailed = false

        startTask = Task { [weak self] in
            do {
                try await self?.beginTranscription(
                    sessionID: sessionID,
                )
            } catch {
                guard let self, session.acceptsResult(
                    for: sessionID,
                ) else {
                    return
                }
                _ = await stop(
                    completion: .failed,
                )
            }
        }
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
        guard let sessionID = session.activeID,
              session.beginFinalization(
                  for: sessionID,
              )
        else {
            return lastTranscript
        }

        audioEngine.stop()
        if isTapInstalled {
            audioEngine.inputNode.removeTap(
                onBus: 0,
            )
            isTapInstalled = false
        }
        meter.reset()
        recordingStatus = .stopped

        startTask?.cancel()
        startTask = nil

        inputBuilder?.finish()
        inputBuilder = nil

        let analyzer = analyzer
        let recognizerTask = recognizerTask
        self.analyzer = nil
        transcriber = nil
        self.recognizerTask = nil

        await withCheckedContinuation { (continuation: CheckedContinuation<Void, Never>) in
            finalizationContinuation = continuation
            let finalization = Task { [weak self] in
                do {
                    try await analyzer?.finalizeAndFinishThroughEndOfInput()
                } catch {
                    guard let self, session.acceptsResult(
                        for: sessionID,
                    ) else {
                        return
                    }
                    isRecognizerFailed = true
                }
                await recognizerTask?.value
                self?.finishFinalizationWait(
                    for: sessionID,
                )
            }
            finalizationTask = finalization
            timeoutTask = Task { [weak self] in
                try? await Task.sleep(
                    for: Self.finalizationTimeout,
                )
                guard !Task.isCancelled else {
                    return
                }
                guard let self, session.acceptsResult(
                    for: sessionID,
                ),
                    finalizationContinuation != nil
                else {
                    return
                }
                isTimedOut = true
                finalization.cancel()
                recognizerTask?.cancel()
                Task {
                    await analyzer?.cancelAndFinishNow()
                }
                finishFinalizationWait(
                    for: sessionID,
                )
            }
        }
        if session.acceptsResult(
            for: sessionID,
        ) {
            timeoutTask?.cancel()
            timeoutTask = nil
            finalizationTask = nil
        }

        guard session.finish(
            for: sessionID,
        ) else {
            return nil
        }

        let completion: DSpeechCompletion = switch requestedCompletion {
        case .finished:
            isTimedOut ? .timedOut : (isRecognizerFailed ? .interrupted : .finished)
        case .timedOut, .interrupted, .cancelled, .failed:
            requestedCompletion
        }

        audioMeter = 0.0
        DSpeechAudioSession.deactivate()

        let finalized = String(
            finalizedText.characters,
        )
        let rawText: String = switch completion {
        case .finished:
            finalized
        case .timedOut, .interrupted, .cancelled, .failed:
            text ?? finalized
        }
        let correctedText = corrector.correct(
            text: rawText,
        )
        text = correctedText.isEmpty ? nil : correctedText
        let confidenceSpans: [DSpeechConfidenceSpan] = switch completion {
        case .finished:
            DSpeechConfidenceSpan.from(
                transcription: finalizedText,
            )
        case .timedOut, .interrupted, .cancelled, .failed:
            []
        }
        let transcript = DSpeechTranscript(
            rawText: rawText,
            correctedText: correctedText,
            locale: locale,
            engine: .speechAnalyzer,
            completion: completion,
            confidenceSpans: confidenceSpans,
        )
        lastTranscript = transcript
        return transcript
    }

    @discardableResult
    public func cancel() -> DSpeechTranscript? {
        guard session.cancel() != nil else {
            return lastTranscript
        }

        startTask?.cancel()
        startTask = nil
        finalizationTask?.cancel()
        timeoutTask?.cancel()
        finishFinalizationWait()
        recognizerTask?.cancel()
        recognizerTask = nil
        inputBuilder?.finish()
        inputBuilder = nil
        if let analyzer {
            Task {
                await analyzer.cancelAndFinishNow()
            }
        }
        analyzer = nil
        transcriber = nil

        audioEngine.stop()
        if isTapInstalled {
            audioEngine.inputNode.removeTap(
                onBus: 0,
            )
            isTapInstalled = false
        }
        meter.reset()
        audioMeter = 0.0
        recordingStatus = .stopped
        DSpeechAudioSession.deactivate()

        let rawText = text ?? String(
            finalizedText.characters,
        )
        let correctedText = corrector.correct(
            text: rawText,
        )
        text = correctedText.isEmpty ? nil : correctedText
        let transcript = DSpeechTranscript(
            rawText: rawText,
            correctedText: correctedText,
            locale: locale,
            engine: .speechAnalyzer,
            completion: .cancelled,
        )
        lastTranscript = transcript
        return transcript
    }

    private func finishFinalizationWait(
        for sessionID: UUID,
    ) {
        guard session.acceptsResult(
            for: sessionID,
        ) else {
            return
        }
        finishFinalizationWait()
    }

    private func finishFinalizationWait() {
        let continuation = finalizationContinuation
        finalizationContinuation = nil
        continuation?.resume()
    }

    private func beginTranscription(
        sessionID: UUID,
    ) async throws {
        let route = try DSpeechAudioSession.activate()

        guard let resolvedLocale = await DictationTranscriber.supportedLocale(
            equivalentTo: locale,
        ) else {
            throw DSpeechError.unavailable
        }
        try Task.checkCancellation()

        var isFarField = false
        switch route {
        case .builtIn:
            isFarField = true
        case .headset:
            break
        }

        let transcriber = DSpeechAnalyzerConfiguration.makeTranscriber(
            locale: resolvedLocale,
            isFarField: isFarField,
            isConfidenceIncluded: true,
        )
        self.transcriber = transcriber

        let analyzer = SpeechAnalyzer(
            modules: [transcriber],
        )
        self.analyzer = analyzer

        try await DSpeechAnalyzerConfiguration.setContext(
            on: analyzer,
            contextualStrings: contextualStrings,
        )
        try Task.checkCancellation()

        try await DSpeechAnalyzerConfiguration.installModelIfNeeded(
            transcriber: transcriber,
        )
        try Task.checkCancellation()

        guard let analyzerFormat = await SpeechAnalyzer.bestAvailableAudioFormat(
            compatibleWith: [transcriber],
        ) else {
            throw DSpeechError.unavailable
        }
        try Task.checkCancellation()

        let (inputSequence, inputBuilder) = AsyncStream<AnalyzerInput>.makeStream()
        self.inputBuilder = inputBuilder

        recognizerTask = Task { [weak self] in
            do {
                for try await result in transcriber.results {
                    guard let self, session.acceptsResult(
                        for: sessionID,
                    ) else {
                        return
                    }
                    if result.isFinal {
                        finalizedText += result.text
                        text = String(
                            finalizedText.characters,
                        )
                    } else {
                        text = String(
                            (finalizedText + result.text).characters,
                        )
                    }
                }
            } catch {
                guard let self, session.acceptsResult(
                    for: sessionID,
                ) else {
                    return
                }
                isRecognizerFailed = true
            }
            guard let self, session.acceptsResult(
                for: sessionID,
            ),
                !self.session.isFinalizing
            else {
                return
            }
            Task { [weak self] in
                _ = await self?.stop(
                    completion: .interrupted,
                )
            }
        }

        try await analyzer.start(
            inputSequence: inputSequence,
        )

        try Task.checkCancellation()

        audioEngine = AVAudioEngine()
        let (inputNode, recordingFormat) = try prepareInputNode(
            route: route,
        )
        let converter = converter
        let meter = meter
        inputNode.installTap(
            onBus: 0,
            bufferSize: Self.tapBufferSize,
            format: recordingFormat,
        ) { buffer, _ in
            meter.process(
                buffer: buffer,
            )

            guard let converted = try? converter.convert(
                buffer: buffer,
                to: analyzerFormat,
            ) else {
                return
            }
            inputBuilder.yield(
                AnalyzerInput(
                    buffer: converted,
                ),
            )
        }
        isTapInstalled = true

        audioEngine.prepare()
        try audioEngine.start()

        recordingStatus = .recording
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
}
