import json
import unittest

from app.models import (
    ReportPerformanceSummary,
    ReportPrediction,
    ReportRecord,
    ReportRequest,
    ReportStatistics,
)
from app.report_builder import build_csv, build_json


def sample_report() -> ReportRequest:
    return ReportRequest(
        student=1,
        name="Ana",
        academic_year="2025-2026",
        records=[
            ReportRecord(
                subject="Algoritmos",
                course="1º",
                academic_year="2025-2026",
                score=8.5,
            ),
            ReportRecord(
                subject="Bases de datos",
                course="1º",
                academic_year="2025-2026",
                score=None,
            ),
        ],
    )


class ReportBuilderTests(unittest.TestCase):
    def test_csv_contains_header_and_records(self):
        csv_content = build_csv(sample_report())
        lines = csv_content.strip().splitlines()

        self.assertEqual(len(lines), 3)
        self.assertIn("student,name,academic_year,subject", lines[0])
        self.assertIn("Algoritmos", lines[1])
        self.assertIn("8.5", lines[1])
        self.assertIn("Bases de datos", lines[2])

    def test_json_contains_academic_and_historical_data(self):
        data = json.loads(build_json(sample_report()))

        self.assertEqual(data["student"], 1)
        self.assertEqual(data["name"], "Ana")
        self.assertEqual(len(data["records"]), 2)
        self.assertEqual(data["records"][0]["score"], 8.5)
        self.assertIsNone(data["records"][1]["score"])

    def test_basic_json_does_not_include_extras(self):
        data = json.loads(build_json(sample_report()))

        self.assertNotIn("statistics", data)
        self.assertNotIn("predictions", data)
        self.assertNotIn("summary", data)

    def test_basic_csv_keeps_original_columns(self):
        csv_content = build_csv(sample_report())
        header = csv_content.strip().splitlines()[0]

        self.assertEqual(
            header,
            "student,name,academic_year,subject,course,"
            "record_academic_year,score,study_hours",
        )

    def test_json_includes_statistics(self):
        report = sample_report().model_copy(update={
            "statistics": ReportStatistics(
                total_enrollments=2,
                passed=1,
                failed=0,
                average=8.5,
            )
        })

        data = json.loads(build_json(report))

        self.assertEqual(data["statistics"]["total_enrollments"], 2)
        self.assertEqual(data["statistics"]["passed"], 1)
        self.assertEqual(data["statistics"]["failed"], 0)
        self.assertEqual(data["statistics"]["average"], 8.5)

    def test_csv_includes_statistics_columns(self):
        report = sample_report().model_copy(update={
            "statistics": ReportStatistics(
                total_enrollments=2,
                passed=1,
                failed=0,
                average=8.5,
            )
        })

        csv_content = build_csv(report)
        lines = csv_content.strip().splitlines()

        self.assertIn("total_enrollments", lines[0])
        self.assertIn("passed", lines[0])
        self.assertIn("failed", lines[0])
        self.assertIn("average", lines[0])
        self.assertIn(",2,1,0,8.5", lines[1])

    def test_json_includes_predictions_and_summary(self):
        report = sample_report().model_copy(update={
            "predictions": [
                ReportPrediction(
                    subject="Algoritmos",
                    course="1º",
                    academic_year="2025-2026",
                    predicted_grade=7.5,
                    strategy_used="difficulty",
                )
            ],
            "summary": ReportPerformanceSummary(
                best_subject="Algoritmos",
                best_grade=8.5,
                worst_subject="Bases de datos",
                worst_grade=None,
                course_count=1,
                message="Some grades are missing",
            ),
        })

        data = json.loads(build_json(report))

        self.assertEqual(len(data["predictions"]), 1)
        self.assertEqual(data["predictions"][0]["predicted_grade"], 7.5)
        self.assertEqual(data["predictions"][0]["strategy_used"], "difficulty")
        self.assertEqual(data["summary"]["best_subject"], "Algoritmos")
        self.assertEqual(data["summary"]["course_count"], 1)
        self.assertEqual(
            data["summary"]["message"],
            "Some grades are missing",
        )

    def test_csv_combines_all_extras(self):
        report = sample_report().model_copy(update={
            "statistics": ReportStatistics(
                total_enrollments=2,
                passed=1,
                failed=0,
                average=8.5,
            ),
            "predictions": [
                ReportPrediction(
                    subject="Algoritmos",
                    course="1º",
                    academic_year="2025-2026",
                    predicted_grade=7.5,
                    strategy_used="difficulty",
                )
            ],
            "summary": ReportPerformanceSummary(
                best_subject="Algoritmos",
                best_grade=8.5,
                worst_subject=None,
                worst_grade=None,
                course_count=1,
                message="No grades registered for some subjects",
            ),
        })

        csv_content = build_csv(report)
        lines = csv_content.strip().splitlines()

        self.assertIn("total_enrollments", lines[0])
        self.assertIn("predicted_grade", lines[0])
        self.assertIn("best_subject", lines[0])
        self.assertIn("Algoritmos", lines[1])
        self.assertIn("7.5", lines[1])
        self.assertIn("difficulty", lines[1])
        self.assertIn("No grades registered for some subjects", lines[1])


if __name__ == "__main__":
    unittest.main()
