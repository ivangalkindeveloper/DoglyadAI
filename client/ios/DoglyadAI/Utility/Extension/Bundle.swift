import Foundation

extension Bundle {
    static var shortVersion: Version {
        let parts = dictionaryString(
            key: .CFBundleShortVersionString,
        ).split(
            separator: ".",
        ).compactMap {
            Int(
                $0,
            )
        }
        guard parts.count >= 3 else {
            return Version(
                major: 1,
                minor: 0,
                patch: 0,
            )
        }
        return Version(
            major: parts[
                0,
            ],
            minor: parts[
                1,
            ],
            patch: parts[
                2,
            ],
        )
    }

    enum KeyString: String {
        case CFBundleShortVersionString
        case CFBundleVersion
        case ENVIRONMENT
        case BASE_URL
        case APP_CHECK_DEBUG_TOKEN
    }

    static func dictionaryString(
        key: KeyString,
    ) -> String {
        main.object(
            forInfoDictionaryKey: key.rawValue,
        ) as! String
    }
}
