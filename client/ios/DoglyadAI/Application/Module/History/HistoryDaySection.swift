import Foundation

struct HistoryDaySection: Identifiable {
    let day: Date
    let title: String
    var reports: [UltrasoundExaminationReport]

    init(
        day: Date,
        title: String,
        reports: [UltrasoundExaminationReport],
    ) {
        self.day = day
        self.title = title
        self.reports = reports
    }

    var id: Date {
        day
    }
}
