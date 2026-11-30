import AVFAudio
import Foundation
import Speech

final class DSpeechAudioRelay: @unchecked Sendable {
    private static let replaySeconds: Double = 1.0
    private let lock = NSLock()
    private var request: SFSpeechAudioBufferRecognitionRequest?
    private var ring: [AVAudioPCMBuffer] = []
    private var ringWriteIndex = 0
    private var ringFilled = 0

    init() {}

    func prepare(
        format: AVAudioFormat,
        bufferFrames: AVAudioFrameCount,
    ) {
        let framesPerSecond = format.sampleRate
        let slots = max(
            2,
            Int(
                (Self.replaySeconds * framesPerSecond / Double(
                    bufferFrames,
                )).rounded(
                    .up,
                ),
            ),
        )

        let capacity = bufferFrames * 2
        let buffers = (0 ..< slots).compactMap {
            _ in
            AVAudioPCMBuffer(
                pcmFormat: format,
                frameCapacity: capacity,
            )
        }

        lock.lock()
        defer {
            lock.unlock()
        }

        request = nil
        ring = buffers
        ringWriteIndex = 0
        ringFilled = 0
    }

    func append(
        buffer: AVAudioPCMBuffer,
    ) {
        lock.lock()
        defer {
            lock.unlock()
        }

        request?.append(
            buffer,
        )
        remember(
            buffer: buffer,
        )
    }

    func attach(
        newRequest: SFSpeechAudioBufferRecognitionRequest,
    ) {
        lock.lock()
        defer {
            lock.unlock()
        }

        request = newRequest
        for buffer in orderedRingBuffers() {
            newRequest.append(
                buffer,
            )
        }
    }

    func detach() {
        lock.lock()
        defer {
            lock.unlock()
        }

        request = nil
    }

    func reset() {
        lock.lock()
        defer {
            lock.unlock()
        }

        request = nil
        ring = []
        ringWriteIndex = 0
        ringFilled = 0
    }

    private func remember(
        buffer: AVAudioPCMBuffer,
    ) {
        guard !ring.isEmpty else {
            return
        }
        guard let source = buffer.floatChannelData else {
            return
        }

        let slot = ring[
            ringWriteIndex,
        ]
        guard let destination = slot.floatChannelData else {
            return
        }
        guard buffer.format.channelCount == slot.format.channelCount else {
            return
        }

        let frames = min(
            buffer.frameLength,
            slot.frameCapacity,
        )
        let bytes = Int(
            frames,
        ) * MemoryLayout<Float>.size
        for channel in 0 ..< Int(
            slot.format.channelCount,
        ) {
            memcpy(
                destination[
                    channel,
                ],
                source[
                    channel,
                ],
                bytes,
            )
        }
        slot.frameLength = frames

        ringWriteIndex = (ringWriteIndex + 1) % ring.count
        ringFilled = min(
            ringFilled + 1,
            ring.count,
        )
    }

    private func orderedRingBuffers() -> [AVAudioPCMBuffer] {
        guard ringFilled > 0 else {
            return []
        }

        let start = (ringWriteIndex - ringFilled + ring.count) % ring.count

        return (0 ..< ringFilled).map {
            ring[
                (start + $0) % ring.count,
            ]
        }
    }
}
