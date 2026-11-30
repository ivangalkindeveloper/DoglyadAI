import DoglyadAINetwork
import FirebaseAppCheck
import Foundation

struct AppCheckHttpInterceptor: DHttpInterceptorProtocol {
    init() {}

    func adapt(
        urlRequest: URLRequest,
    ) async throws -> URLRequest {
        let token = try await AppCheck.appCheck().token(
            forcingRefresh: false,
        )
        var request = urlRequest
        request.setValue(
            token.token,
            forHTTPHeaderField: DHttpHeader.firebaseAppCheck,
        )
        return request
    }
}
