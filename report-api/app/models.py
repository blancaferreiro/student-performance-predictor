from typing import Literal

from pydantic import BaseModel, Field


class ReportRecord(BaseModel):
    subject: str
    course: str | None = None
    academic_year: str | None = None
    score: float | None = Field(default=None, ge=0, le=10)
    study_hours: float | None = Field(default=None, ge=0)


class ReportStatistics(BaseModel):
    total_enrollments: int = Field(ge=0)
    passed: int = Field(ge=0)
    failed: int = Field(ge=0)
    average: float | None = Field(default=None, ge=0, le=10)


class ReportPrediction(BaseModel):
    subject: str | None = None
    course: str | None = None
    academic_year: str | None = None
    predicted_grade: float | None = Field(default=None, ge=0, le=10)
    strategy_used: str | None = None
    message: str | None = None


class ReportPerformanceSummary(BaseModel):
    best_subject: str | None = None
    best_grade: float | None = Field(default=None, ge=0, le=10)
    worst_subject: str | None = None
    worst_grade: float | None = Field(default=None, ge=0, le=10)
    course_count: int = Field(default=0, ge=0)
    message: str | None = None


class ReportRequest(BaseModel):
    student: int | str
    name: str
    academic_year: str | None = None
    records: list[ReportRecord]
    statistics: ReportStatistics | None = None
    predictions: list[ReportPrediction] | None = None
    summary: ReportPerformanceSummary | None = None


class ReportResponse(BaseModel):
    filename: str
    media_type: str
    content: str


ReportFormat = Literal["csv", "json"]
