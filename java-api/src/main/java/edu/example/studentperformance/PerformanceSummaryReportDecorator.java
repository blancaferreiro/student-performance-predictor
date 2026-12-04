package edu.example.studentperformance;

import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

public class PerformanceSummaryReportDecorator extends ReportDecorator {

    public PerformanceSummaryReportDecorator(AcademicReport delegate) {
        super(delegate);

        List<ReportRecord> records = delegate.getRecords() == null
                ? List.of()
                : delegate.getRecords();

        ReportRecord best = null;
        ReportRecord worst = null;
        Set<String> courses = new LinkedHashSet<>();

        for (ReportRecord record : records) {
            String courseKey = courseKey(record);

            if (courseKey != null) {
                courses.add(courseKey);
            }

            if (record.getScore() == null) {
                continue;
            }

            if (best == null || record.getScore() > best.getScore()) {
                best = record;
            }

            if (worst == null || record.getScore() < worst.getScore()) {
                worst = record;
            }
        }

        String message = best == null
                ? "No grades registered"
                : null;

        getExtras().setPerformanceSummary(
                new ReportPerformanceSummary(
                        best == null ? null : best.getSubject(),
                        best == null ? null : best.getScore(),
                        worst == null ? null : worst.getSubject(),
                        worst == null ? null : worst.getScore(),
                        courses.size(),
                        message
                )
        );
    }

    private String courseKey(ReportRecord record) {
        if (record.getCourseId() != null) {
            return "id:" + record.getCourseId();
        }

        if (record.getCourse() != null && !record.getCourse().isBlank()) {
            return "course:" + record.getCourse();
        }

        if (record.getAcademicYear() != null && !record.getAcademicYear().isBlank()) {
            return "year:" + record.getAcademicYear();
        }

        return null;
    }
}
