import csv
import io
import json

from .models import ReportPrediction, ReportRecord, ReportRequest

BASE_COLUMNS = [
    "student",
    "name",
    "academic_year",
    "subject",
    "course",
    "record_academic_year",
    "score",
    "study_hours",
]

STATISTICS_COLUMNS = [
    "total_enrollments",
    "passed",
    "failed",
    "average",
]

PREDICTION_COLUMNS = [
    "predicted_grade",
    "prediction_strategy",
    "prediction_message",
]

SUMMARY_COLUMNS = [
    "best_subject",
    "best_grade",
    "worst_subject",
    "worst_grade",
    "course_count",
    "summary_message",
]


def build_json(report: ReportRequest) -> str:
    data = report.model_dump(exclude={"statistics", "predictions", "summary"})

    if report.statistics is not None:
        data["statistics"] = report.statistics.model_dump()

    if report.predictions is not None:
        data["predictions"] = [
            prediction.model_dump()
            for prediction in report.predictions
        ]

    if report.summary is not None:
        data["summary"] = report.summary.model_dump()

    return json.dumps(data, ensure_ascii=False, indent=2)


def build_csv(report: ReportRequest) -> str:
    columns = list(BASE_COLUMNS)

    if report.statistics is not None:
        columns.extend(STATISTICS_COLUMNS)

    if report.predictions is not None:
        columns.extend(PREDICTION_COLUMNS)

    if report.summary is not None:
        columns.extend(SUMMARY_COLUMNS)

    output = io.StringIO()
    writer = csv.DictWriter(output, fieldnames=columns)
    writer.writeheader()

    if not report.records:
        row = base_row(report, None)
        apply_statistics(row, report)
        apply_summary(row, report)

        if report.predictions is not None:
            apply_prediction(
                row,
                report.predictions[0] if report.predictions else None,
            )

        writer.writerow(row)
        return output.getvalue()

    for record in report.records:
        row = base_row(report, record)
        apply_statistics(row, report)
        apply_summary(row, report)

        if report.predictions is not None:
            apply_prediction(row, matching_prediction(report, record))

        writer.writerow(row)

    return output.getvalue()


def base_row(report: ReportRequest, record: ReportRecord | None) -> dict:
    return {
        "student": report.student,
        "name": report.name,
        "academic_year": report.academic_year or "",
        "subject": record.subject if record else "",
        "course": (record.course or "") if record else "",
        "record_academic_year": (record.academic_year or "") if record else "",
        "score": (
            ""
            if record is None or record.score is None
            else record.score
        ),
        "study_hours": (
            ""
            if record is None or record.study_hours is None
            else record.study_hours
        ),
    }


def apply_statistics(row: dict, report: ReportRequest) -> None:
    if report.statistics is None:
        return

    statistics = report.statistics
    row["total_enrollments"] = statistics.total_enrollments
    row["passed"] = statistics.passed
    row["failed"] = statistics.failed
    row["average"] = "" if statistics.average is None else statistics.average


def apply_summary(row: dict, report: ReportRequest) -> None:
    if report.summary is None:
        return

    summary = report.summary
    row["best_subject"] = summary.best_subject or ""
    row["best_grade"] = "" if summary.best_grade is None else summary.best_grade
    row["worst_subject"] = summary.worst_subject or ""
    row["worst_grade"] = "" if summary.worst_grade is None else summary.worst_grade
    row["course_count"] = summary.course_count
    row["summary_message"] = summary.message or ""


def apply_prediction(
    row: dict,
    prediction: ReportPrediction | None,
) -> None:
    if prediction is None:
        row["predicted_grade"] = ""
        row["prediction_strategy"] = ""
        row["prediction_message"] = ""
        return

    row["predicted_grade"] = (
        "" if prediction.predicted_grade is None
        else prediction.predicted_grade
    )
    row["prediction_strategy"] = prediction.strategy_used or ""
    row["prediction_message"] = prediction.message or ""


def matching_prediction(
    report: ReportRequest,
    record: ReportRecord,
) -> ReportPrediction | None:
    if not report.predictions:
        return None

    for prediction in report.predictions:
        if (
            prediction.subject == record.subject
            and prediction.course == record.course
            and prediction.academic_year == record.academic_year
        ):
            return prediction

    return None
