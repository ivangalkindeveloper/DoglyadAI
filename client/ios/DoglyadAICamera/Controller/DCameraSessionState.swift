public enum DCameraSessionState {
    case loading
    case running
    case capturing
    case stopped
    case failed(error: Error)
}
