from __future__ import annotations

from datetime import UTC, datetime

import pytest

from app.core.configuration.configuration import Configuration
from app.core.localization.language_code import LanguageCode
from app.error import InvalidReportResponseError, ReportMeasurementsMismatchError, UnverifiedReportSectionError
from app.model.ultrasound.ultrasound_examination_data import UltrasoundExaminationData
from app.model.ultrasound.ultrasound_examination_report import UltrasoundExaminationReport
from app.model.ultrasound.ultrasound_report_preview_response import UltrasoundReportPreviewResponse
from app.prompt import PromptFactory
from app.service.report.report_validator import ReportValidator


@pytest.mark.parametrize(
    "field",
    ["description", "conclusion", "recommendations", "descriptionRemarks"],
)
@pytest.mark.parametrize(
    "separated",
    [False, True],
)
def test_report_rejects_three_copies_of_a_complete_sentence(
    field: str,
    separated: bool,
) -> None:
    sentence = "Необходима консультация уролога для исключения урологических заболеваний."
    text = "\n".join(
        (
            sentence + (f" Separate finding number {index}." if separated else "")
            for index in range(
                3,
            )
        ),
    )
    report = UltrasoundReportPreviewResponse.model_validate(
        {field: text},
    )
    with pytest.raises(
        InvalidReportResponseError,
    ):
        ReportValidator.validate_repetition(
            report,
        )


def test_repetition_validation_accepts_two_sentences_and_an_unfinished_third() -> None:
    sentence = "Необходима консультация уролога для исключения урологических заболеваний."
    ReportValidator.validate_repetition(
        UltrasoundReportPreviewResponse(
            descriptionRemarks="\n".join(
                [sentence, sentence, sentence[:-1]],
            ),
        ),
    )


def test_repetition_validation_preserves_short_findings_and_decimal_measurements() -> None:
    report = UltrasoundExaminationReport(
        description="\n".join(
            (
                f"Segment {index}: No focal lesion. The measured length is {index}.5 mm."
                for index in range(
                    1,
                    5,
                )
            ),
        ),
        conclusion="No focal lesion.",
    )
    before = report.model_dump()
    ReportValidator.validate_repetition(
        report,
    )
    assert report.model_dump() == before


@pytest.mark.parametrize(
    "field",
    ["description", "conclusion", "recommendations", "descriptionRemarks"],
)
def test_report_rejects_repeated_sentence_pair_in_each_streamed_section(
    field: str,
) -> None:
    block = (
        "В описании не указана информация о размере левой доли щитовидной железы. "  # noqa: RUF001
        "Необходимо указать размер левой доли щитовидной железы."
    )
    report = UltrasoundReportPreviewResponse.model_validate(
        {
            field: "Initial text. "
            + "\n".join(
                [block] * 3,
            )
            + " Trailing text."
        },
    )
    with pytest.raises(
        InvalidReportResponseError,
    ):
        ReportValidator.validate_repetition(
            report,
        )


def test_repetition_validation_preserves_measurements_and_cross_section_findings() -> None:
    finding = "The left thyroid lobe is unchanged, with a smooth contour and homogeneous echotexture."
    measurements = " ".join(
        (
            f"The left thyroid lobe has a smooth contour and homogeneous echotexture; measured length is {value} mm."
            for value in [50, 51, 52]
        ),
    )
    report = UltrasoundExaminationReport(
        description=measurements,
        conclusion=finding,
        recommendations=finding,
        descriptionRemarks=finding + " " + finding,
    )
    before = report.model_dump()
    ReportValidator.validate_repetition(
        report,
    )
    assert report.model_dump() == before


def _examination(
    description: str,
    complaints: str | None = None,
) -> UltrasoundExaminationData:
    return UltrasoundExaminationData(
        ultrasoundExaminationTypeId="bladder",
        photos=[],
        examinationNumber="UNIT-42",
        patientName="Test Patient",
        patientGender="female",
        patientDateOfBirth=datetime(
            1991,
            1,
            1,
            tzinfo=UTC,
        ),
        patientComplaints=complaints,
        examinationDescription=description,
        isPatientPreparedForExamination=True,
        isPatientConsent=True,
    )


@pytest.mark.parametrize(
    "language,description,conclusion,complaints,source",
    [
        (
            LanguageCode.RU,
            "Стенка 2,7 мм. Заключение: Эхопризнаки взвеси. Объём 180 мл. Жалобы на дискомфорт.",
            "Эхопризнаки взвеси.",
            "дискомфорт",
            "Стенка 2,7 мм. Объём 180 мл. Заключение: Эхопризнаки взвеси.",
        ),
        (
            LanguageCode.EN,
            "Wall 2.7 mm. Impression: Suspension present. Volume 180 ml. Complaints: Discomfort.",
            "Suspension present.",
            "Discomfort",
            "Wall 2.7 mm. Volume 180 ml. Impression: Suspension present.",
        ),
    ],
)
def test_proven_misplaced_sections_are_removed_without_losing_following_findings(
    configuration: Configuration,
    language: LanguageCode,
    description: str,
    conclusion: str,
    complaints: str,
    source: str,
) -> None:
    report = UltrasoundExaminationReport(
        description=description,
        conclusion=conclusion,
    )
    ReportValidator(
        configuration,
    ).validate_content(
        report,
        _examination(
            source,
            complaints,
        ),
        language_code=language,
    )
    assert "180" in report.description and "2.7" in report.description.replace(
        ",",
        ".",
    )
    assert report.conclusion == conclusion
    assert "Заключение" not in report.description and "Impression" not in report.description
    assert "Жалобы" not in report.description and "Complaints" not in report.description


def test_findings_can_be_mentioned_in_description_and_conclusion(
    configuration: Configuration,
) -> None:
    report = UltrasoundExaminationReport(
        description="Suspension present. Wall 2.7 mm.",
        conclusion="Suspension present.",
    )
    ReportValidator(
        configuration,
    ).validate_content(
        report,
        _examination(
            "Wall 2.7 mm. Suspension present.",
        ),
        language_code=LanguageCode.EN,
    )
    assert report.description == "Suspension present. Wall 2.7 mm."


def test_complaint_framing_is_removed_when_the_form_value_keeps_the_preposition(
    configuration: Configuration,
) -> None:
    report = UltrasoundExaminationReport(
        description="Стенка 2,7 мм. Жалобы на дискомфорт.",
        conclusion="Взвесь.",
    )
    ReportValidator(
        configuration,
    ).validate_content(
        report,
        _examination(
            "Стенка 2,7 мм.",
            "на дискомфорт",
        ),
        language_code=LanguageCode.RU,
    )
    assert report.description == "Стенка 2,7 мм."


@pytest.mark.parametrize(
    "description",
    ["Wall 2.8 mm. Volume 180 ml.", "Wall 2.7 mm. Volume 181 ml.", "Wall 2.7 mm."],
)
def test_report_cannot_change_or_drop_explicit_measurements(
    configuration: Configuration,
    description: str,
) -> None:
    report = UltrasoundExaminationReport(
        description=description,
        conclusion="Suspension present.",
    )
    with pytest.raises(
        ReportMeasurementsMismatchError,
    ):
        ReportValidator(
            configuration,
        ).validate_content(
            report,
            _examination(
                "Wall 2.7 mm. Volume 180 ml.",
            ),
            language_code=LanguageCode.EN,
        )


@pytest.mark.parametrize(
    ("language", "milliliter", "cubic_centimeter"),
    [
        (LanguageCode.RU, "мл", "см³"),
        (LanguageCode.RU, "мл", "см^3"),
        (LanguageCode.RU, "мл", "см3"),  # noqa: RUF001
        (LanguageCode.RU, "миллилитров", "см³"),
        (LanguageCode.EN, "ml", "cm³"),
        (LanguageCode.EN, "ml", "cm^3"),
        (LanguageCode.EN, "ml", "cm3"),
    ],
)
@pytest.mark.parametrize(
    "is_cubic_source",
    [False, True],
)
def test_report_accepts_equivalent_cubic_centimeter_and_milliliter_volumes(
    configuration: Configuration,
    language: LanguageCode,
    milliliter: str,
    cubic_centimeter: str,
    is_cubic_source: bool,
) -> None:
    source_unit = cubic_centimeter if is_cubic_source else milliliter
    report_unit = milliliter if is_cubic_source else cubic_centimeter
    ReportValidator(
        configuration,
    ).validate_content(
        UltrasoundExaminationReport(
            description=f"305 {report_unit}.",
            conclusion="No additional findings.",
        ),
        _examination(
            f"305 {source_unit}.",
        ),
        language_code=language,
    )


@pytest.mark.parametrize(
    ("language", "source_unit", "description"),
    [
        (LanguageCode.RU, "см³", "306 мл."),
        (LanguageCode.RU, "см^3", "306 мл."),
        (LanguageCode.RU, "см3", "306 мл."),  # noqa: RUF001
        (LanguageCode.RU, "миллилитров", "306 см³."),
        (LanguageCode.RU, "миллилитров", "No measurements supplied."),
        (LanguageCode.EN, "cm³", "306 ml."),
        (LanguageCode.EN, "cm^3", "306 ml."),
        (LanguageCode.EN, "cm3", "306 ml."),
        (LanguageCode.RU, "см³", "305 см."),
        (LanguageCode.EN, "cm³", "305 cm."),
        (LanguageCode.RU, "см³", "No measurements supplied."),
        (LanguageCode.EN, "cm³", "No measurements supplied."),
    ],
)
def test_report_rejects_changed_or_missing_cubic_centimeter_volumes(
    configuration: Configuration,
    language: LanguageCode,
    source_unit: str,
    description: str,
) -> None:
    with pytest.raises(
        ReportMeasurementsMismatchError,
    ):
        ReportValidator(
            configuration,
        ).validate_content(
            UltrasoundExaminationReport(
                description=description,
                conclusion="No additional findings.",
            ),
            _examination(
                f"305 {source_unit}.",
            ),
            language_code=language,
        )


def test_unverified_conclusion_is_not_silently_deleted(
    configuration: Configuration,
) -> None:
    report = UltrasoundExaminationReport(
        description="Wall 2.7 mm. Conclusion: An additional finding.",
        conclusion="Suspension.",
    )
    with pytest.raises(
        UnverifiedReportSectionError,
    ):
        ReportValidator(
            configuration,
        ).validate_content(
            report,
            _examination(
                "Wall 2.7 mm.",
            ),
            language_code=LanguageCode.EN,
        )


def test_dictated_conclusion_is_a_separate_prompt_source_and_template_is_not_evidence(
    configuration: Configuration,
) -> None:
    prompt = PromptFactory(
        LanguageCode.RU,
        configuration,
    ).build_prompt(
        _examination(
            "Стенка 2,7 мм. Заключение: Эхопризнаки взвеси.",
        ),
        "Мочевой пузырь",
    )
    assert "Стенка 2,7 мм." in prompt
    assert (
        prompt.count(
            "Эхопризнаки взвеси.",
        )
        == 1
    )
    assert "Заключение, явно продиктованное врачом" in prompt
    assert "Шаблон задаёт структуру и стиль" in configuration.text(
        LanguageCode.RU,
        "reportSystemPrompt",
    )
