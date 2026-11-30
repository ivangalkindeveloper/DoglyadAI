import Foundation
import SwiftData

@Model
public final class UltrasoundExaminationReportDB {
    public var id: UUID
    public var date: Date
    @Relationship(
        deleteRule: .cascade,
    ) public var settingsAI: SettingsAIDB
    @Relationship(
        deleteRule: .cascade,
    ) public var examinationData: UltrasoundExaminationDataDB
    @Relationship(
        deleteRule: .cascade,
    ) public var actualModelReport: UltrasoundExaminationModelReportDB
    @Relationship(
        deleteRule: .cascade,
    ) public var previousModelReports: [UltrasoundExaminationModelReportDB]

    public init(
        id: UUID = UUID(),
        date: Date,
        settingsAI: SettingsAIDB,
        examinationData: UltrasoundExaminationDataDB,
        actualModelReport: UltrasoundExaminationModelReportDB,
        previousModelReports: [UltrasoundExaminationModelReportDB],
    ) {
        self.id = id
        self.date = date
        self.settingsAI = settingsAI
        self.examinationData = examinationData
        self.actualModelReport = actualModelReport
        self.previousModelReports = previousModelReports
    }
}
