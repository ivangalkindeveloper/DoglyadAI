import DoglyadAIDatabase
import Foundation

struct UltrasoundExaminationDraftForm: Equatable, Sendable {
    let examinationNumber: String
    let patientName: String
    let patientGender: PatientGender
    let patientDateOfBirth: Date
    let patientHeightCM: String
    let patientWeightKG: String
    let patientComplaints: String
    let examinationDescription: String
    let isPatientPreparedForExamination: Bool

    init(
        examinationNumber: String,
        patientName: String,
        patientGender: PatientGender,
        patientDateOfBirth: Date,
        patientHeightCM: String,
        patientWeightKG: String,
        patientComplaints: String,
        examinationDescription: String,
        isPatientPreparedForExamination: Bool,
    ) {
        self.examinationNumber = examinationNumber
        self.patientName = patientName
        self.patientGender = patientGender
        self.patientDateOfBirth = patientDateOfBirth
        self.patientHeightCM = patientHeightCM
        self.patientWeightKG = patientWeightKG
        self.patientComplaints = patientComplaints
        self.examinationDescription = examinationDescription
        self.isPatientPreparedForExamination = isPatientPreparedForExamination
    }
}

extension UltrasoundExaminationDraftForm {
    static func fromDB(
        db: UltrasoundExaminationDraftDB,
    ) -> UltrasoundExaminationDraftForm {
        UltrasoundExaminationDraftForm(
            examinationNumber: db.examinationNumber,
            patientName: db.patientName,
            patientGender: PatientGender(
                rawValue: db.patientGenderRawValue,
            ) ?? .male,
            patientDateOfBirth: db.patientDateOfBirth,
            patientHeightCM: db.patientHeightCM,
            patientWeightKG: db.patientWeightKG,
            patientComplaints: db.patientComplaints,
            examinationDescription: db.examinationDescription,
            isPatientPreparedForExamination: db.isPatientPreparedForExamination,
        )
    }

    func toDB(
        photos: [UltrasoundExaminationDraftPhotoDB] = [],
    ) -> UltrasoundExaminationDraftDB {
        UltrasoundExaminationDraftDB(
            examinationNumber: examinationNumber,
            patientName: patientName,
            patientGenderRawValue: patientGender.rawValue,
            patientDateOfBirth: patientDateOfBirth,
            patientHeightCM: patientHeightCM,
            patientWeightKG: patientWeightKG,
            patientComplaints: patientComplaints,
            examinationDescription: examinationDescription,
            isPatientPreparedForExamination: isPatientPreparedForExamination,
            photos: photos,
        )
    }
}
