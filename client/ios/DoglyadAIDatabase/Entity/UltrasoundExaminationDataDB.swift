import Foundation
import SwiftData

@Model
public final class UltrasoundExaminationDataDB {
    public var ultrasoundExaminationTypeId: String
    @Relationship(
        deleteRule: .cascade,
    ) public var photos: [UltrasoundExaminationScanPhotoDB]
    public var examinationNumber: String
    public var patientName: String
    public var patientGenderRawValue: String
    public var patientDateOfBirth: Date
    public var patientHeight: Double?
    public var patientWeight: Double?
    public var patientComplaints: String?
    public var examinationDescription: String
    public var isPatientPreparedForExamination: Bool = true
    public var isPatientConsent: Bool = false

    public init(
        ultrasoundExaminationTypeId: String,
        photos: [UltrasoundExaminationScanPhotoDB] = [],
        examinationNumber: String,
        patientName: String,
        patientGenderRawValue: String,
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
        self.patientGenderRawValue = patientGenderRawValue
        self.patientDateOfBirth = patientDateOfBirth
        self.patientHeight = patientHeight
        self.patientWeight = patientWeight
        self.patientComplaints = patientComplaints
        self.examinationDescription = examinationDescription
        self.isPatientPreparedForExamination = isPatientPreparedForExamination
        self.isPatientConsent = isPatientConsent
    }
}
