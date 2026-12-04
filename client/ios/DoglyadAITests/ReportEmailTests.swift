@testable import DoglyadAI
import Foundation
import Testing
import UIKit

struct ReportEmailTests {
    init() {}

    @MainActor
    @Test
    func reportEmailContainsCompressedScanPhotos() throws {
        let sourceImage = UIGraphicsImageRenderer(
            size: CGSize(
                width: 40,
                height: 20,
            ),
        ).image { context in
            UIColor.white.setFill()
            context.fill(
                CGRect(
                    x: 0,
                    y: 0,
                    width: 40,
                    height: 20,
                ),
            )
        }
        let report = UltrasoundExaminationReport(
            date: Date(
                timeIntervalSince1970: 0,
            ),
            settingsAI: SettingsAI(
                selectedNeuralModelId: "test",
                isMarkdown: false,
                temperature: nil,
                maxTokens: nil,
            ),
            examinationData: UltrasoundExaminationData(
                ultrasoundExaminationTypeId: "test",
                photos: [UltrasoundExaminationScanPhoto(
                    image: sourceImage,
                )],
                examinationNumber: "Examination#0",
                patientName: "Patient",
                patientGender: .male,
                patientDateOfBirth: Date(
                    timeIntervalSince1970: 0,
                ),
                patientHeight: 180,
                patientWeight: 80,
                patientComplaints: nil,
                examinationDescription: "Description",
                isPatientPreparedForExamination: true,
                isPatientConsent: true,
            ),
            actualModelReport: UltrasoundExaminationModelReport(
                date: Date(
                    timeIntervalSince1970: 0,
                ),
                modelId: "test",
                description: "Description",
                conclusion: "Conclusion",
                recommendations: nil,
            ),
            previousModelReports: [],
        )

        let email = try report.makeEmail(
            recipientEmail: "doctor@example.com",
            scanPhotoEncodingOptions: ScanPhotoEncodingOptions(
                resizeMaxDimension: 10,
                compressionQuality: 0.8,
            ),
            l10n: VoiceLocalizationTestSupport.l10n(
                code: "en",
            ),
        )

        #expect(
            email.recipientEmail == "doctor@example.com",
        )
        #expect(
            try report.shareSubject(
                l10n: VoiceLocalizationTestSupport.l10n(
                    code: "ru",
                ),
            ) == "Протокол исследования: Examination#0",
        )
        #expect(
            email.attachments.count == 1,
        )
        #expect(
            email.attachments[
                0,
            ].fileName == "ultrasound-1.jpg",
        )
        #expect(
            email.attachments[
                0,
            ].mimeType == "image/jpeg",
        )
        let attachmentImage = try #require(
            UIImage(
                data: email.attachments[
                    0,
                ].data,
            ),
        )
        #expect(
            attachmentImage.size.width <= 10,
        )
        #expect(
            attachmentImage.size.height <= 10,
        )

        let payload = try JSONEncoder().encode(
            email,
        )
        let json = try #require(
            JSONSerialization.jsonObject(
                with: payload,
            ) as? [String: Any],
        )
        #expect(
            json[
                "subject",
            ] as? String == "Examination report: Examination#0",
        )
        let attachments = try #require(
            json[
                "attachments",
            ] as? [[String: Any]],
        )
        let encodedData = try #require(
            attachments.first?[
                "data",
            ] as? String,
        )
        #expect(
            Data(
                base64Encoded: encodedData,
            ) == email.attachments[
                0,
            ].data,
        )
    }
}
