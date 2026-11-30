import DoglyadAIDatabase
import Foundation

struct UltrasoundExaminationData: Codable, Equatable {
    let ultrasoundExaminationTypeId: String
    let photos: [UltrasoundExaminationScanPhoto]
    let examinationNumber: String
    let patientName: String
    let patientGender: PatientGender
    let patientDateOfBirth: Date
    let patientHeight: Double?
    let patientWeight: Double?
    let patientComplaints: String?
    let examinationDescription: String
    let isPatientPreparedForExamination: Bool
    let isPatientConsent: Bool

    init(
        ultrasoundExaminationTypeId: String,
        photos: [UltrasoundExaminationScanPhoto],
        examinationNumber: String,
        patientName: String,
        patientGender: PatientGender,
        patientDateOfBirth: Date,
        patientHeight: Double?,
        patientWeight: Double?,
        patientComplaints: String?,
        examinationDescription: String,
        isPatientPreparedForExamination: Bool,
        isPatientConsent: Bool,
    ) {
        self.ultrasoundExaminationTypeId = ultrasoundExaminationTypeId
        self.photos = photos
        self.examinationNumber = examinationNumber
        self.patientName = patientName
        self.patientGender = patientGender
        self.patientDateOfBirth = patientDateOfBirth
        self.patientHeight = patientHeight
        self.patientWeight = patientWeight
        self.patientComplaints = patientComplaints
        self.examinationDescription = examinationDescription
        self.isPatientPreparedForExamination = isPatientPreparedForExamination
        self.isPatientConsent = isPatientConsent
    }
}

extension UltrasoundExaminationData {
    static func fromDB(
        db: UltrasoundExaminationDataDB,
    ) -> UltrasoundExaminationData {
        UltrasoundExaminationData(
            ultrasoundExaminationTypeId: db.ultrasoundExaminationTypeId,
            photos: db.photos.map {
                UltrasoundExaminationScanPhoto.fromDB(
                    db: $0,
                )
            },
            examinationNumber: db.examinationNumber,
            patientName: db.patientName,
            patientGender: PatientGender(
                rawValue: db.patientGenderRawValue,
            ) ?? .male,
            patientDateOfBirth: db.patientDateOfBirth,
            patientHeight: db.patientHeight,
            patientWeight: db.patientWeight,
            patientComplaints: db.patientComplaints,
            examinationDescription: db.examinationDescription,
            isPatientPreparedForExamination: db.isPatientPreparedForExamination,
            isPatientConsent: db.isPatientConsent,
        )
    }

    func toDB() -> UltrasoundExaminationDataDB {
        UltrasoundExaminationDataDB(
            ultrasoundExaminationTypeId: ultrasoundExaminationTypeId,
            photos: photos.map {
                $0.toDB()
            },
            examinationNumber: examinationNumber,
            patientName: patientName,
            patientGenderRawValue: patientGender.rawValue,
            patientDateOfBirth: patientDateOfBirth,
            patientHeight: patientHeight,
            patientWeight: patientWeight,
            patientComplaints: patientComplaints,
            examinationDescription: examinationDescription,
            isPatientPreparedForExamination: isPatientPreparedForExamination,
            isPatientConsent: isPatientConsent,
        )
    }
}
