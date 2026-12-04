package edu.example.studentperformance;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

public class PredictionReportDecorator extends ReportDecorator {

    private final PredictionProvider predictionProvider;
    private final CourseRepository courseRepository;

    public PredictionReportDecorator(
            AcademicReport delegate,
            PredictionProvider predictionProvider,
            CourseRepository courseRepository) {
        super(delegate);

        this.predictionProvider = predictionProvider;
        this.courseRepository = courseRepository;

        getExtras().setPredictions(buildPredictions(delegate));
    }

    private List<ReportPrediction> buildPredictions(AcademicReport report) {
        List<ReportRecord> records = report.getRecords() == null
                ? List.of()
                : report.getRecords();

        List<ReportPrediction> predictions = new ArrayList<>();

        if (records.isEmpty()) {
            predictions.add(new ReportPrediction(
                    null, null, null, null, null,
                    "No enrollments available"
            ));
            return predictions;
        }

        List<ReportRecord> latestRecords = selectLatestCourse(records);

        for (ReportRecord record : latestRecords) {
            if (record.getSubjectId() == null || record.getCourseId() == null) {
                predictions.add(new ReportPrediction(
                        record.getSubject(),
                        record.getCourse(),
                        record.getAcademicYear(),
                        null,
                        null,
                        "Enrollment data unavailable"
                ));
                continue;
            }

            try {
                PredictionResult result = predictionProvider.predict(
                        report.getStudentId(),
                        record.getSubjectId(),
                        record.getCourseId(),
                        "difficulty"
                );

                predictions.add(new ReportPrediction(
                        record.getSubject(),
                        record.getCourse(),
                        record.getAcademicYear(),
                        result.getPredictedGrade(),
                        result.getStrategyUsed(),
                        null
                ));

            } catch (IOException exception) {
                predictions.add(new ReportPrediction(
                        record.getSubject(),
                        record.getCourse(),
                        record.getAcademicYear(),
                        null,
                        null,
                        "Prediction service unavailable"
                ));

            } catch (NoSuchElementException exception) {
                predictions.add(new ReportPrediction(
                        record.getSubject(),
                        record.getCourse(),
                        record.getAcademicYear(),
                        null,
                        null,
                        "Prediction data unavailable"
                ));

            } catch (InterruptedException exception) {
                Thread.currentThread().interrupt();
                predictions.add(new ReportPrediction(
                        record.getSubject(),
                        record.getCourse(),
                        record.getAcademicYear(),
                        null,
                        null,
                        "Prediction interrupted"
                ));
            }
        }

        return predictions;
    }

    private List<ReportRecord> selectLatestCourse(List<ReportRecord> records) {
        Course latest = null;

        for (ReportRecord record : records) {
            if (record.getCourseId() == null) {
                continue;
            }

            Course candidate = courseRepository.findById(record.getCourseId());

            if (candidate == null) {
                continue;
            }

            if (latest == null || compareCourses(candidate, latest) > 0) {
                latest = candidate;
            }
        }

        if (latest != null) {
            List<ReportRecord> selected = new ArrayList<>();

            for (ReportRecord record : records) {
                if (record.getCourseId() != null
                        && record.getCourseId() == latest.getId()) {
                    selected.add(record);
                }
            }

            return selected;
        }

        String latestYear = null;

        for (ReportRecord record : records) {
            String year = record.getAcademicYear();

            if (year != null && !year.isBlank()
                    && (latestYear == null || year.compareTo(latestYear) > 0)) {
                latestYear = year;
            }
        }

        if (latestYear != null) {
            List<ReportRecord> selected = new ArrayList<>();

            for (ReportRecord record : records) {
                if (latestYear.equals(record.getAcademicYear())) {
                    selected.add(record);
                }
            }

            return selected;
        }

        return records;
    }

    private int compareCourses(Course candidate, Course current) {
        int comparison = nullSafe(candidate.getEndDate())
                .compareTo(nullSafe(current.getEndDate()));

        if (comparison != 0) {
            return comparison;
        }

        comparison = nullSafe(candidate.getStartDate())
                .compareTo(nullSafe(current.getStartDate()));

        if (comparison != 0) {
            return comparison;
        }

        return Integer.compare(candidate.getId(), current.getId());
    }

    private String nullSafe(String value) {
        return value == null ? "" : value;
    }
}
