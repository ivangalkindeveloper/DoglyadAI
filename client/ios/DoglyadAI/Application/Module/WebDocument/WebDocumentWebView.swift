import DoglyadAIUI
import SwiftUI
import WebKit

struct WebDocumentBottomSheetWebView: UIViewRepresentable, DViewProtocol {
    @Environment(
        \.locale,
    ) private var locale
    @EnvironmentObject var theme: DTheme
    private let url: URL
    private let topInset: CGFloat
    private let bottomInset: CGFloat
    private let onLoaded: () -> Void
    private let onFailed: (Error) -> Void
    private var stateIdentifier = "webDocument.loading"
    private var html: String?

    init(
        url: URL,
        topInset: CGFloat,
        bottomInset: CGFloat,
        onLoaded: @escaping () -> Void,
        onFailed: @escaping (Error) -> Void,
        stateIdentifier: String = "webDocument.loading",
        html: String? = nil,
    ) {
        self.url = url
        self.topInset = topInset
        self.bottomInset = bottomInset
        self.onLoaded = onLoaded
        self.onFailed = onFailed
        self.stateIdentifier = stateIdentifier
        self.html = html
    }

    func makeCoordinator() -> Coordinator {
        Coordinator(
            parent: self,
        )
    }

    func makeUIView(
        context: Context,
    ) -> WKWebView {
        let backgroundColor = UIColor(
            color.grayscaleBackgroundWeak,
        )
        let webView = WKWebView()
        webView.isOpaque = false
        webView.backgroundColor = backgroundColor
        webView.scrollView.backgroundColor = backgroundColor
        webView.underPageBackgroundColor = backgroundColor
        webView.navigationDelegate = context.coordinator
        let language = locale.language.languageCode?.identifier ?? "en"
        var components = URLComponents(
            url: url,
            resolvingAgainstBaseURL: false,
        )
        components?.queryItems = [
            URLQueryItem(
                name: "lang",
                value: language,
            ),
            URLQueryItem(
                name: "topInset",
                value: WebDocumentViewModel.insetString(
                    value: topInset,
                ),
            ),
            URLQueryItem(
                name: "bottomInset",
                value: WebDocumentViewModel.insetString(
                    value: bottomInset,
                ),
            ),
        ]
        var request = URLRequest(
            url: components?.url ?? url,
        )
        request.cachePolicy = .reloadIgnoringLocalCacheData
        #if DEBUG && DOGLYAD_REGRESSION
            if UserDefaults.standard.bool(
                forKey: "regressionDocumentFailure",
            ) {
                request.url = URL(
                    string: "http://127.0.0.1:18766/regression-document",
                )!
            }
        #endif
        webView.accessibilityIdentifier = "webDocument.contentLoading"
        if let html {
            webView.loadHTMLString(
                html,
                baseURL: request.url,
            )
        } else {
            webView.load(
                request,
            )
        }
        return webView
    }

    func updateUIView(
        _ webView: WKWebView,
        context: Context,
    ) {
        context.coordinator.parent = self
        if context.coordinator.isLoaded {
            webView.accessibilityIdentifier = stateIdentifier
        }
        context.coordinator.applyInsets(
            to: webView,
        )
    }

    final class Coordinator: NSObject, WKNavigationDelegate {
        var parent: WebDocumentBottomSheetWebView
        private(set) var isLoaded = false
        private var appliedTopInset: CGFloat?
        private var appliedBottomInset: CGFloat?

        init(
            parent: WebDocumentBottomSheetWebView,
        ) {
            self.parent = parent
        }

        func applyInsets(
            to webView: WKWebView,
        ) {
            guard isLoaded else {
                return
            }
            let topInset = parent.topInset
            let bottomInset = parent.bottomInset
            guard appliedTopInset != topInset || appliedBottomInset != bottomInset else {
                return
            }
            appliedTopInset = topInset
            appliedBottomInset = bottomInset
            webView.evaluateJavaScript(
                "window.doglyadSetInsets && window.doglyadSetInsets("
                    + "\(WebDocumentViewModel.insetString(value: topInset)),"
                    + "\(WebDocumentViewModel.insetString(value: bottomInset)))",
            )
        }

        func webView(
            _: WKWebView,
            decidePolicyFor navigationAction: WKNavigationAction,
            decisionHandler: @escaping (WKNavigationActionPolicy) -> Void,
        ) {
            if let url = navigationAction.request.url,
               url.scheme == "mailto"
            {
                UIApplication.shared.open(
                    url,
                )
                decisionHandler(
                    .cancel,
                )
                return
            }
            decisionHandler(
                .allow,
            )
        }

        func webView(
            _ webView: WKWebView,
            didFinish _: WKNavigation!,
        ) {
            isLoaded = true
            webView.accessibilityIdentifier = parent.stateIdentifier
            applyInsets(
                to: webView,
            )
            parent.onLoaded()
        }

        func webView(
            _: WKWebView,
            didFail _: WKNavigation!,
            withError error: Error,
        ) {
            parent.onFailed(
                error,
            )
        }

        func webView(
            _: WKWebView,
            didFailProvisionalNavigation _: WKNavigation!,
            withError error: Error,
        ) {
            parent.onFailed(
                error,
            )
        }
    }
}
