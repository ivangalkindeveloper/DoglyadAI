import DoglyadAIDatabase
import UIKit

struct ScanPhotoEncodingOptions {
    let resizeMaxDimension: Double
    let compressionQuality: Double

    init(
        resizeMaxDimension: Double,
        compressionQuality: Double,
    ) {
        self.resizeMaxDimension = resizeMaxDimension
        self.compressionQuality = compressionQuality
    }
}
