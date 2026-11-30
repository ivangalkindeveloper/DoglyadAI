import Combine
@testable import DoglyadAI
import DoglyadAIDatabase
import Foundation
import Router
import SwiftData
import Testing
import UIKit

@MainActor
@Suite(
    .serialized,
)
struct ReportRemarksTests {
    init() {}

    @Test
    func requestPreservesPhotoIdentityAndNormalizedOrientation() throws {
        let original = UIGraphicsImageRenderer(
            size: CGSize(
                width: 80,
                height: 40,
            ),
        ).image { context in
            UIColor.white.setFill()
            context.fill(
                CGRect(
                    x: 0,
                    y: 0,
                    width: 80,
                    height: 40,
                ),
            )
        }
        let rotated = try UIImage(
            cgImage: #require(
                original.cgImage,
            ),
            scale: 1,
            orientation: .right,
        )
        let photo = UltrasoundExaminationScanPhoto(
            image: rotated,
        )
        #expect(
            photo.image.imageOrientation == .up,
        )
        let encoder = JSONEncoder()
        encoder.userInfo[
            .scanPhotoEncodingOptions,
        ] = ScanPhotoEncodingOptions(
            resizeMaxDimension: 16,
            compressionQuality: 0.5,
        )
        let encoded = try encoder.encode(
            photo,
        )
        let decoded = try JSONDecoder().decode(
            UltrasoundExaminationScanPhoto.self,
            from: encoded,
        )
        #expect(
            decoded.id == photo.id,
        )
        #expect(
            max(
                decoded.image.size.width,
                decoded.image.size.height,
            ) <= 16,
        )
        let json = try #require(
            JSONSerialization.jsonObject(
                with: encoded,
            ) as? [String: Any],
        )
        #expect(
            try UUID(
                uuidString: #require(
                    json[
                        "id",
                    ] as? String,
                ),
            ) == photo.id,
        )
    }

    @Test
    func responseDecodesRemarksAndExportsProtocolText() throws {
        let photoId = UUID()
        let json = """
        {"date":0,"modelId":"test","description":"Findings","conclusion":"Conclusion",
         "recommendations":null,"descriptionRemarks":"Description remark",
         "photoRemarks":[{"photoId":"\(photoId)","points":[{"x":0.25,"y":0.75,"title":"Image finding","description":"Image remark"}]}]}
        """
        let report = try JSONDecoder().decode(
            UltrasoundExaminationModelReport.self,
            from: Data(
                json.utf8,
            ),
        )
        #expect(
            report.descriptionRemarks == "Description remark",
        )
        #expect(
            report.photoRemarks.first?.photoId == photoId,
        )
        #expect(
            report.photoRemarks.first?.points.first?.x == 0.25,
        )
        #expect(
            report.photoRemarks.first?.points.first?.title == "Image finding",
        )
        #expect(
            report.photoRemarks.first?.points.first?.description == "Image remark",
        )
        let text = try report.plainText(
            l10n: VoiceLocalizationTestSupport.l10n(
                code: "en",
            ),
        )
        #expect(
            text.contains(
                "Findings",
            ),
        )
        #expect(
            text.contains(
                "Description remarks\nDescription remark",
            ),
        )
        #expect(
            !text.contains(
                "Image remark",
            ),
        )
    }

    @Test
    func reportHistoryPersistsRemarksAndCascadesTheirDeletion() throws {
        let schema = Schema(
            [
                SettingsAIDB.self,
                UltrasoundExaminationReportDB.self,
                UltrasoundExaminationDataDB.self,
                UltrasoundExaminationScanPhotoDB.self,
                UltrasoundExaminationModelReportDB.self,
                UltrasoundExaminationPhotoRemarksDB.self,
                UltrasoundExaminationPhotoRemarkPointDB.self,
            ],
        )
        let container = try ModelContainer(
            for: schema,
            configurations: ModelConfiguration(
                isStoredInMemoryOnly: true,
            ),
        )
        let context = ModelContext(
            container,
        )
        let photoId = UUID()
        let point = UltrasoundExaminationPhotoRemarkPoint(
            x: 0.25,
            y: 0.75,
            title: "Current image finding",
            description: "Current image remark",
        )
        let current = UltrasoundExaminationModelReport(
            date: Date(),
            modelId: "current",
            description: "Findings",
            conclusion: "Conclusion",
            recommendations: nil,
            descriptionRemarks: "Current description remark",
            photoRemarks: [UltrasoundExaminationPhotoRemarks(
                photoId: photoId,
                points: [point],
            )],
        )
        let previous = UltrasoundExaminationModelReport(
            date: Date(),
            modelId: "previous",
            description: "Findings",
            conclusion: "Conclusion",
            recommendations: nil,
            descriptionRemarks: "Previous description remark",
            photoRemarks: [UltrasoundExaminationPhotoRemarks(
                photoId: photoId,
                points: [
                    UltrasoundExaminationPhotoRemarkPoint(
                        x: 0.5,
                        y: 0.5,
                        title: "Previous image finding",
                        description: "Previous image remark",
                    ),
                ],
            )],
        )
        let image = UIGraphicsImageRenderer(
            size: CGSize(
                width: 4,
                height: 4,
            ),
        ).image { _ in }
        let report = UltrasoundExaminationReport(
            date: Date(),
            settingsAI: SettingsAI(
                selectedNeuralModelId: "current",
                isMarkdown: false,
                temperature: nil,
                maxTokens: nil,
            ),
            examinationData: UltrasoundExaminationData(
                ultrasoundExaminationTypeId: "test",
                photos: [UltrasoundExaminationScanPhoto(
                    id: photoId,
                    image: image,
                )],
                examinationNumber: "0",
                patientName: "Patient",
                patientGender: .male,
                patientDateOfBirth: Date(),
                patientHeight: nil,
                patientWeight: nil,
                patientComplaints: nil,
                examinationDescription: "Input description",
                isPatientPreparedForExamination: true,
                isPatientConsent: true,
            ),
            actualModelReport: current,
            previousModelReports: [previous],
        )
        context.insert(
            report.toDB(),
        )
        try context.save()
        let reopenedContext = ModelContext(
            container,
        )
        let stored = try #require(
            reopenedContext.fetch(
                FetchDescriptor<UltrasoundExaminationReportDB>(),
            ).first,
        )
        let restored = UltrasoundExaminationReport.fromDB(
            db: stored,
        )
        #expect(
            restored.actualModelReport.descriptionRemarks == current.descriptionRemarks,
        )
        #expect(
            restored.actualModelReport.photoRemarks.first?.photoId == photoId,
        )
        #expect(
            restored.actualModelReport.photoRemarks.first?.points.first?.id == point.id,
        )
        #expect(
            restored.actualModelReport.photoRemarks.first?.points.first?.y == point.y,
        )
        #expect(
            restored.actualModelReport.photoRemarks.first?.points.first?.title == point.title,
        )
        #expect(
            restored.actualModelReport.photoRemarks.first?.points.first?.description == point.description,
        )
        #expect(
            restored.previousModelReports.first?.descriptionRemarks == previous.descriptionRemarks,
        )
        #expect(
            restored.previousModelReports.first?.photoRemarks.first?.points.first?.description == "Previous image remark",
        )
        #expect(
            restored.previousModelReports.first?.photoRemarks.first?.points.first?.title == "Previous image finding",
        )
        reopenedContext.delete(
            stored,
        )
        try reopenedContext.save()
        #expect(
            try reopenedContext.fetchCount(
                FetchDescriptor<UltrasoundExaminationPhotoRemarksDB>(),
            ) == 0,
        )
        #expect(
            try reopenedContext.fetchCount(
                FetchDescriptor<UltrasoundExaminationPhotoRemarkPointDB>(),
            ) == 0,
        )
    }

    @Test
    func photoViewerRestoresVisibilityAndShowsOnlyCurrentPhotoRemarks() async throws {
        let container = DependencyContainer.previewable
        let settings = container.userSettingsRepository
        let initialIsPhotoRemarks = try await settings.getIsPhotoRemarks()
        let initialIsDescriptionRemarks = try await settings.getIsDescriptionRemarks()
        let initialIsRemarksVisible = try await settings.getIsRemarksVisible()
        try await settings.setIsPhotoRemarks(
            isEnabled: false,
        )
        try await settings.setIsDescriptionRemarks(
            isEnabled: false,
        )
        try await settings.setIsRemarksVisible(
            isVisible: false,
        )
        #expect(
            try await !settings.getIsPhotoRemarks(),
        )
        #expect(
            try await !settings.getIsDescriptionRemarks(),
        )
        let root = SubscriptionRootViewModel(
            container: container,
        )
        let first = UltrasoundExaminationScanPhoto(
            image: UIImage(),
            thumbnail: UIImage(),
        )
        let second = UltrasoundExaminationScanPhoto(
            image: UIImage(),
            thumbnail: UIImage(),
        )
        let point = UltrasoundExaminationPhotoRemarkPoint(
            x: 0.5,
            y: 0.5,
            title: "Image finding",
            description: "Image remark",
        )
        let arguments = PhotoViewArguments(
            getPhotos: {
                [first, second]
            },
            getPhotoRemarks: {
                [UltrasoundExaminationPhotoRemarks(
                    photoId: first.id,
                    points: [point],
                )]
            },
            initialPhotoID: first.id,
        )
        let model = makeViewer(
            container: container,
            root: root,
            arguments: arguments,
        )
        model.onInit()
        await model.lastTask?.value
        switch model.state.isRemarksVisible {
        case false: break
        default:
            Issue.record(
                "Expected hidden photo remarks",
            )
        }
        #expect(
            !model.remarkPoints(
                for: model.state.selectedPhotoID,
            ).isEmpty,
        )
        #expect(
            model.remarkPoints(
                for: first.id,
            ).first?.id == point.id,
        )
        #expect(
            model.remarkPoints(
                for: second.id,
            ).isEmpty,
        )
        model.setRemarksVisibility(
            isVisible: true,
        )
        await model.lastTask?.value
        #expect(
            try await settings.getIsRemarksVisible(),
        )
        model.setRemarksVisibility(
            isVisible: false,
        )
        await model.lastTask?.value
        switch model.state.isRemarksVisible {
        case false: break
        default:
            Issue.record(
                "Expected hidden photo remarks",
            )
        }
        #expect(
            try await !settings.getIsRemarksVisible(),
        )
        model.setRemarksVisibility(
            isVisible: true,
        )
        await model.lastTask?.value
        model.onPhotoSelected(
            photoID: second.id,
        )
        #expect(
            model.remarkPoints(
                for: model.state.selectedPhotoID,
            ).isEmpty,
        )
        switch model.state.isRemarksVisible {
        case true: break
        default:
            Issue.record(
                "Expected visible photo remarks",
            )
        }
        let reopened = makeViewer(
            container: container,
            root: root,
            arguments: arguments,
        )
        reopened.onInit()
        await reopened.lastTask?.value
        switch reopened.state.isRemarksVisible {
        case true: break
        default:
            Issue.record(
                "The saved visibility must survive reopening",
            )
        }
        model.onTapRemark(
            point: point,
        )
        #expect(
            model.router.sheet?.type == .photoRemark,
        )
        #expect(
            (model.router.sheet?.arguments as? PhotoRemarkArguments)?.title == point.title,
        )
        #expect(
            (model.router.sheet?.arguments as? PhotoRemarkArguments)?.description == point.description,
        )
        try await settings.setIsPhotoRemarks(
            isEnabled: initialIsPhotoRemarks,
        )
        try await settings.setIsDescriptionRemarks(
            isEnabled: initialIsDescriptionRemarks,
        )
        try await settings.setIsRemarksVisible(
            isVisible: initialIsRemarksVisible,
        )
    }

    private func makeViewer(
        container: DependencyContainer,
        root: SubscriptionRootViewModel,
        arguments: PhotoViewArguments,
    ) -> PhotoViewViewModel {
        PhotoViewViewModel(
            container: container,
            router: DRouter(
                initialRoute: RouteScreen(
                    type: .photoView,
                    arguments: arguments,
                ),
            ),
            getSubscriptionStatus: {
                root.status
            },
            observeSubscriptionStatus: {
                root.observeStatus(
                    observer: $0,
                )
            },
            onSubscriptionStatusUpdated: {
                root.update(
                    status: $0,
                )
            },
            getSettingsAI: {
                root.resolveSettingsAI()
            },
            onRefreshSubscriptionStatus: {},
            arguments: arguments,
        )
    }
}
