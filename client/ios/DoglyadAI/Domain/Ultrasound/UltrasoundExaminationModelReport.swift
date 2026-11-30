import DoglyadAIDatabase
import Foundation

struct UltrasoundExaminationModelReport: Identifiable, Codable, Equatable, Sendable {
    var id: UUID = .init()
    let date: Date
    let modelId: String
    let description: String
    let conclusion: String
    let recommendations: String?
    let descriptionRemarks: String?
    let photoRemarks: [UltrasoundExaminationPhotoRemarks]
    var generation = UltrasoundReportGeneration()

    init(
        id: UUID = UUID(),
        date: Date,
        modelId: String,
        description: String,
        conclusion: String,
        recommendations: String?,
        descriptionRemarks: String? = nil,
        photoRemarks: [UltrasoundExaminationPhotoRemarks] = [],
        generation: UltrasoundReportGeneration = .init(),
    ) {
        self.id = id
        self.date = date
        self.modelId = modelId
        self.description = description
        self.conclusion = conclusion
        self.recommendations = recommendations
        self.descriptionRemarks = descriptionRemarks
        self.photoRemarks = photoRemarks
        self.generation = generation
    }
}

private extension UltrasoundExaminationModelReport {
    enum CodingKeys: String, CodingKey {
        case date,
             modelId,
             description,
             conclusion,
             recommendations,
             descriptionRemarks,
             photoRemarks
    }
}

extension UltrasoundExaminationModelReport {
    func plainText(
        l10n: L10N,
    ) -> String {
        var sections: [String] = []
        if !description.isEmpty {
            sections.append(
                "\(String(localized: l10n[.reportDescriptionTitle]))\n\(description)",
            )
        }
        if !conclusion.isEmpty {
            sections.append(
                "\(String(localized: l10n[.reportConclusionTitle]))\n\(conclusion)",
            )
        }
        if let recommendations {
            sections.append(
                "\(String(localized: l10n[.reportRecommendationsTitle]))\n\(recommendations)",
            )
        }
        if let descriptionRemarks {
            sections.append(
                "\(String(localized: l10n[.reportDescriptionRemarksTitle]))\n\(descriptionRemarks)",
            )
        }
        return sections.joined(
            separator: "\n\n",
        )
    }

    func markdownText(
        l10n: L10N,
    ) -> String {
        var sections: [String] = []
        if !description.isEmpty {
            sections.append(
                "### \(String(localized: l10n[.reportDescriptionTitle]))\n\(description)",
            )
        }
        if !conclusion.isEmpty {
            sections.append(
                "### \(String(localized: l10n[.reportConclusionTitle]))\n\(conclusion)",
            )
        }
        if let recommendations {
            sections.append(
                "### \(String(localized: l10n[.reportRecommendationsTitle]))\n\(recommendations)",
            )
        }
        if let descriptionRemarks {
            sections.append(
                "### \(String(localized: l10n[.reportDescriptionRemarksTitle]))\n\(descriptionRemarks)",
            )
        }
        return sections.joined(
            separator: "\n\n",
        )
    }

    static func fromDB(
        db: UltrasoundExaminationModelReportDB,
    ) -> UltrasoundExaminationModelReport {
        UltrasoundExaminationModelReport(
            id: db.id,
            date: db.date,
            modelId: db.modelId,
            description: db.reportDescription,
            conclusion: db.conclusion,
            recommendations: db.recommendations,
            descriptionRemarks: db.descriptionRemarks,
            photoRemarks: db.photoRemarks.map {
                UltrasoundExaminationPhotoRemarks.fromDB(
                    db: $0,
                )
            },
            generation: UltrasoundReportGeneration(
                status: UltrasoundReportGenerationStatus(
                    rawValue: db.generation?.status ?? "completed",
                ) ?? .interrupted,
                id: db.generation?.id,
                requestData: db.generation?.requestData,
                sequence: db.generation?.sequence ?? -1,
            ),
        )
    }

    func toDB() -> UltrasoundExaminationModelReportDB {
        UltrasoundExaminationModelReportDB(
            id: id,
            date: date,
            modelId: modelId,
            description: description,
            conclusion: conclusion,
            recommendations: recommendations,
            descriptionRemarks: descriptionRemarks,
            photoRemarks: photoRemarks.map {
                $0.toDB()
            },
            generation: UltrasoundReportGenerationDB(
                status: generation.status.rawValue,
                id: generation.id,
                requestData: generation.requestData,
                sequence: generation.sequence,
            ),
        )
    }
}
