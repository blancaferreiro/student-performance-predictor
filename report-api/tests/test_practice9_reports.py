import csv
import io
import json

from app.models import (
    ReportPerformanceSummary,
    ReportPrediction,
    ReportRecord,
    ReportRequest,
    ReportStatistics,
)
from app.report_builder import build_csv, build_json


def sample_records():
    return [
        ReportRecord(
            subject="Algoritmos",
            course="1º",
            academic_year="2025-2026",
            score=8.5,
            study_hours=12.5,
        ),
        ReportRecord(
            subject="Bases de datos",
            course="1º",
            academic_year="2025-2026",
            score=None,
            study_hours=8.0,
        ),
    ]


def sample_report(**overrides):
    data = {
        "student": 1,
        "name": "Ana",
        "academic_year": "2025-2026",
        "records": sample_records(),
    }
    data.update(overrides)
    return ReportRequest(**data)


def parse_csv(content):
    return list(csv.DictReader(io.StringIO(content)))


def test_json_report_is_not_null():
    assert build_json(sample_report()) is not None


def test_json_report_is_valid_json():
    data = json.loads(build_json(sample_report()))

    assert isinstance(data, dict)


def test_json_report_contains_student_information():
    data = json.loads(build_json(sample_report()))

    assert data["student"] == 1
    assert data["name"] == "Ana"


def test_json_report_contains_all_enrollments():
    data = json.loads(build_json(sample_report()))

    assert len(data["records"]) == 2
    assert data["records"][0]["subject"] == "Algoritmos"
    assert data["records"][1]["subject"] == "Bases de datos"


def test_json_report_handles_empty_enrollments():
    data = json.loads(build_json(sample_report(records=[])))

    assert data["records"] == []


def test_json_report_preserves_null_grades():
    data = json.loads(build_json(sample_report()))

    assert data["records"][1]["score"] is None


def test_json_report_preserves_study_hours():
    data = json.loads(build_json(sample_report()))

    assert data["records"][0]["study_hours"] == 12.5
    assert data["records"][1]["study_hours"] == 8.0


def test_json_report_contains_academic_statistics():
    report = sample_report(
        statistics=ReportStatistics(
            total_enrollments=2,
            passed=1,
            failed=0,
            average=8.5,
        )
    )

    data = json.loads(build_json(report))

    assert data["statistics"]["total_enrollments"] == 2
    assert data["statistics"]["passed"] == 1


def test_json_report_contains_academic_predictions():
    report = sample_report(
        predictions=[
            ReportPrediction(
                subject="Algoritmos",
                course="1º",
                academic_year="2025-2026",
                predicted_grade=7.5,
                strategy_used="difficulty",
            )
        ]
    )

    data = json.loads(build_json(report))

    assert data["predictions"][0]["predicted_grade"] == 7.5
    assert data["predictions"][0]["strategy_used"] == "difficulty"


def test_json_report_contains_performance_summary():
    report = sample_report(
        summary=ReportPerformanceSummary(
            best_subject="Algoritmos",
            best_grade=8.5,
            worst_subject="Bases de datos",
            worst_grade=None,
            course_count=1,
            message="Some grades are missing",
        )
    )

    data = json.loads(build_json(report))

    assert data["summary"]["best_subject"] == "Algoritmos"
    assert data["summary"]["course_count"] == 1


def test_csv_report_is_not_null():
    assert build_csv(sample_report()) is not None


def test_csv_report_contains_expected_headers():
    content = build_csv(sample_report())
    reader = csv.DictReader(io.StringIO(content))

    assert reader.fieldnames == [
        "student",
        "name",
        "academic_year",
        "subject",
        "course",
        "record_academic_year",
        "score",
        "study_hours",
    ]


def test_csv_report_contains_student_information():
    rows = parse_csv(build_csv(sample_report()))

    assert rows[0]["student"] == "1"
    assert rows[0]["name"] == "Ana"


def test_csv_report_contains_all_enrollments():
    rows = parse_csv(build_csv(sample_report()))

    assert len(rows) == 2
    assert rows[0]["subject"] == "Algoritmos"
    assert rows[1]["subject"] == "Bases de datos"


def test_csv_report_handles_empty_enrollments():
    rows = parse_csv(build_csv(sample_report(records=[])))

    assert len(rows) == 1
    assert rows[0]["subject"] == ""
    assert rows[0]["student"] == "1"


def test_csv_report_handles_missing_grades():
    rows = parse_csv(build_csv(sample_report()))

    assert rows[1]["score"] == ""


def test_csv_report_preserves_study_hours():
    rows = parse_csv(build_csv(sample_report()))

    assert rows[0]["study_hours"] == "12.5"
    assert rows[1]["study_hours"] == "8.0"


def test_csv_report_handles_special_characters():
    report = sample_report(
        records=[
            ReportRecord(
                subject='Redes, ñandú "avanzado"',
                course="1º",
                academic_year="2025-2026",
                score=7.0,
                study_hours=5.0,
            )
        ]
    )

    rows = parse_csv(build_csv(report))

    assert rows[0]["subject"] == 'Redes, ñandú "avanzado"'


def test_csv_report_contains_academic_statistics():
    report = sample_report(
        statistics=ReportStatistics(
            total_enrollments=2,
            passed=1,
            failed=0,
            average=8.5,
        )
    )

    content = build_csv(report)
    reader = csv.DictReader(io.StringIO(content))
    rows = list(reader)

    assert "total_enrollments" in reader.fieldnames
    assert rows[0]["total_enrollments"] == "2"
    assert rows[0]["passed"] == "1"


def test_csv_report_contains_all_additional_sections():
    report = sample_report(
        statistics=ReportStatistics(
            total_enrollments=2,
            passed=1,
            failed=0,
            average=8.5,
        ),
        predictions=[
            ReportPrediction(
                subject="Algoritmos",
                course="1º",
                academic_year="2025-2026",
                predicted_grade=7.5,
                strategy_used="difficulty",
            )
        ],
        summary=ReportPerformanceSummary(
            best_subject="Algoritmos",
            best_grade=8.5,
            worst_subject="Bases de datos",
            worst_grade=None,
            course_count=1,
            message="Some grades are missing",
        ),
    )

    content = build_csv(report)
    reader = csv.DictReader(io.StringIO(content))
    headers = reader.fieldnames
    rows = list(reader)

    assert "total_enrollments" in headers
    assert "predicted_grade" in headers
    assert "best_subject" in headers
    assert rows[0]["total_enrollments"] == "2"
    assert rows[0]["predicted_grade"] == "7.5"
    assert rows[0]["best_subject"] == "Algoritmos"
