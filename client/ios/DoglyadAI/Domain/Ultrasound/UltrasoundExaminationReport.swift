import DoglyadAIDatabase
import Foundation

struct UltrasoundExaminationReport: Identifiable, Codable, Equatable {
    var id: UUID = .init()
    let date: Date
    let settingsAI: SettingsAI
    let examinationData: UltrasoundExaminationData
    let actualModelReport: UltrasoundExaminationModelReport
    let previousModelReports: [UltrasoundExaminationModelReport]

    init(
        id: UUID = .init(),
        date: Date,
        settingsAI: SettingsAI,
        examinationData: UltrasoundExaminationData,
        actualModelReport: UltrasoundExaminationModelReport,
        previousModelReports: [UltrasoundExaminationModelReport],
    ) {
        self.id = id
        self.date = date
        self.settingsAI = settingsAI
        self.examinationData = examinationData
        self.actualModelReport = actualModelReport
        self.previousModelReports = previousModelReports
    }
}

private extension UltrasoundExaminationReport {
    enum CodingKeys: String, CodingKey {
        case date,
             settingsAI,
             examinationData,
             actualModelReport,
             previousModelReports
    }
}

extension UltrasoundExaminationReport {
    func replacingModelReport(
        model: UltrasoundExaminationModelReport,
        isNewAttempt: Bool = false,
        settings: SettingsAI? = nil,
    ) -> UltrasoundExaminationReport {
        UltrasoundExaminationReport(
            id: id,
            date: date,
            settingsAI: settings ?? settingsAI,
            examinationData: examinationData,
            actualModelReport: model,
            previousModelReports: isNewAttempt ? [actualModelReport] + previousModelReports : previousModelReports,
        )
    }

    func makeEmail(
        recipientEmail: String,
        examinationTypesById: [String: UltrasoundExaminationType],
        scanPhotoEncodingOptions: ScanPhotoEncodingOptions,
        l10n: L10N,
    ) -> ReportEmail {
        ReportEmail(
            recipientEmail: recipientEmail,
            subject: shareSubject(
                examinationTypesById: examinationTypesById,
                l10n: l10n,
            ),
            body: shareMessage(
                l10n: l10n,
            ),
            attachments: examinationData.photos.enumerated().compactMap { index, photo in
                guard let data = photo.encodedJPEGData(
                    options: scanPhotoEncodingOptions,
                ) else {
                    return nil
                }
                return ReportEmailAttachment(
                    fileName: "ultrasound-\(index + 1).jpg",
                    mimeType: "image/jpeg",
                    data: data,
                )
            },
        )
    }

    func shareSubject(
        examinationTypesById: [String: UltrasoundExaminationType],
        l10n: L10N,
    ) -> String {
        let applicationNameLabel = String(
            localized: l10n[
                .applicationNameLabel,
            ],
        )
        let date = date.localized(
            locale: l10n.locale,
        )
        let patientName = examinationData.patientName
        let examinationType = String(
            localized: .forExaminationTypeById(
                types: examinationTypesById,
                id: examinationData.ultrasoundExaminationTypeId,
            ),
        )
        return "\(applicationNameLabel): \(date) \(patientName) \(examinationType)"
    }

    func shareMessage(
        l10n: L10N,
    ) -> String {
        var lines: [String] = [
            "\(String(localized: l10n[.scanExaminationDateLabel]))\n\(date.localized(locale: l10n.locale))",
            "\(String(localized: l10n[.scanExaminationNumberLabel]))\n\(examinationData.examinationNumber)",
            "\(String(localized: l10n[.scanPatientNameLabel]))\n\(examinationData.patientName)",
            "\(String(localized: l10n[.scanPatientGenderLabel]))\n\(String(localized: l10n.forGender(gender: examinationData.patientGender)))",
            "\(String(localized: l10n[.scanPatientDateOfBirthLabel]))\n\(examinationData.patientDateOfBirth.localized(locale: l10n.locale))",
            "\(String(localized: l10n[.scanExaminationDescriptionLabel]))\n\(examinationData.examinationDescription)",
        ]

        if let patientComplaints = examinationData.patientComplaints,
           !patientComplaints.isEmpty
        {
            lines.append(
                "\(String(localized: l10n[.scanPatientComplaintsLabel]))\n\(patientComplaints)",
            )
        }
        lines.append(
            "\(String(localized: l10n[.reportActualModelResponseTitle]))\n\(actualModelReport.plainText(l10n: l10n))",
        )

        if previousModelReports.contains(
            where: \.generation.status.isCompleted,
        ) {
            lines.append(
                String(
                    localized: l10n[
                        .reportPreviousModelResponsesTitle,
                    ],
                ),
            )
            for modelReport in previousModelReports where modelReport.generation.status.isCompleted {
                lines.append(
                    modelReport.plainText(
                        l10n: l10n,
                    ),
                )
            }
        }

        return lines.joined(
            separator: "\n\n",
        )
    }

    static func fromDB(
        db: UltrasoundExaminationReportDB,
    ) -> UltrasoundExaminationReport {
        try UltrasoundExaminationReport(
            id: db.id,
            date: db.date,
            settingsAI: SettingsAI.fromDB(
                db: db.settingsAI,
            ),
            examinationData: UltrasoundExaminationData.fromDB(
                db: db.examinationData,
            ),
            actualModelReport: UltrasoundExaminationModelReport.fromDB(
                db: db.actualModelReport,
            ),
            previousModelReports: db.previousModelReports.map {
                UltrasoundExaminationModelReport.fromDB(
                    db: $0,
                )
            },
        )
    }

    func toDB() -> UltrasoundExaminationReportDB {
        UltrasoundExaminationReportDB(
            id: id,
            date: date,
            settingsAI: settingsAI.toDB(),
            examinationData: examinationData.toDB(),
            actualModelReport: actualModelReport.toDB(),
            previousModelReports: previousModelReports.map {
                $0.toDB()
            },
        )
    }
}
