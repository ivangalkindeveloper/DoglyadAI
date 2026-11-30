import Combine
@testable import DoglyadAICamera
import Foundation
import Testing
import UIKit

@MainActor
struct CameraSessionTests {
    init() {}

    @Test
    func simulatorPublishesOneStatePerTransitionAndRejectsDuplicateCapture() async throws {
        let camera = DSimulatorCameraController()
        var states: [String] = []
        let observation = camera.$state.sink {
            states.append(
                name(
                    state: $0,
                ),
            )
        }
        defer {
            observation.cancel()
            camera.stopSession()
        }
        camera.takePhoto(
            cropRegion: region(),
        ) { _ in
            Issue.record(
                "A stopped session must not capture",
            )
        }
        camera.startSession()
        camera.startSession()
        let result = await withCheckedContinuation { continuation in
            camera.takePhoto(
                cropRegion: region(),
            ) {
                continuation.resume(
                    returning: $0,
                )
            }
            camera.takePhoto(
                cropRegion: region(),
            ) { _ in
                Issue.record(
                    "An in-flight capture must not be duplicated",
                )
            }
        }
        let image = try result.get()
        #expect(
            image.size.width > 0 && image.size.height > 0,
        )
        #expect(
            abs(
                image.size.width / image.size.height - 1.5,
            ) < 0.02,
        )
        #expect(
            states == ["stopped", "running", "capturing", "running"],
        )
        camera.stopSession()
        #expect(
            name(
                state: camera.state,
            ) == "stopped",
        )
    }

    @Test
    func stoppedCaptureCannotCompleteIntoAReopenedSession() async throws {
        let camera = DSimulatorCameraController()
        defer {
            camera.stopSession()
        }
        camera.startSession()
        var oldCallbackCount = 0
        camera.takePhoto(
            cropRegion: region(),
        ) { _ in
            oldCallbackCount += 1
        }
        camera.stopSession()
        #expect(
            name(
                state: camera.state,
            ) == "stopped",
        )
        camera.startSession()
        let result = await withCheckedContinuation { continuation in
            camera.takePhoto(
                cropRegion: region(),
            ) {
                continuation.resume(
                    returning: $0,
                )
            }
        }
        _ = try result.get()
        #expect(
            oldCallbackCount == 0,
        )
        #expect(
            name(
                state: camera.state,
            ) == "running",
        )
    }

    @Test
    func failedCaptureReturnsToRunningAndAllowsRetry() async throws {
        let camera = DSimulatorCameraController()
        defer {
            camera.stopSession()
        }
        camera.startSession()
        let result = await withCheckedContinuation { continuation in
            camera.takePhoto(
                cropRegion: DCameraCropRegion(
                    rect: .zero,
                    previewSize: .zero,
                ),
            ) {
                continuation.resume(
                    returning: $0,
                )
            }
        }
        guard case .failure = result else {
            Issue.record(
                "Invalid crop must return a capture error",
            )
            return
        }
        #expect(
            name(
                state: camera.state,
            ) == "running",
        )
        let retry = await withCheckedContinuation { continuation in
            camera.takePhoto(
                cropRegion: region(),
            ) {
                continuation.resume(
                    returning: $0,
                )
            }
        }
        #expect(
            try retry.get().size.width > 0,
        )
    }

    @Test
    func deviceControllerDoesNotConfigureOrRunBeforeStart() {
        let camera = DDeviceCameraController()
        #expect(
            name(
                state: camera.state,
            ) == "stopped",
        )
        camera.takePhoto(
            cropRegion: region(),
        ) { _ in
            Issue.record(
                "A stopped device controller must not capture",
            )
        }
        camera.stopSession()
        #expect(
            name(
                state: camera.state,
            ) == "stopped",
        )
    }

    private func region() -> DCameraCropRegion {
        DCameraCropRegion(
            rect: CGRect(
                x: 0,
                y: 100,
                width: 300,
                height: 200,
            ),
            previewSize: CGSize(
                width: 300,
                height: 500,
            ),
        )
    }

    private func name(
        state: DCameraSessionState,
    ) -> String {
        switch state {
        case .loading: "loading"
        case .running: "running"
        case .capturing: "capturing"
        case .stopped: "stopped"
        case .failed: "failed"
        }
    }
}
