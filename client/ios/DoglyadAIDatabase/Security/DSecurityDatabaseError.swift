import Security

public enum DSecurityDatabaseError: Error {
    case unhandled(status: OSStatus)
}
