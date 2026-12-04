package edu.example.studentperformance;

import java.util.List;

public class StatisticsReportDecorator extends ReportDecorator {

    public StatisticsReportDecorator(AcademicReport delegate) {
        super(delegate);

        List<ReportRecord> records = delegate.getRecords() == null
                ? List.of()
                : delegate.getRecords();

        int total = records.size();
        int passed = 0;
        int failed = 0;
        int graded = 0;
        double sum = 0;

        for (ReportRecord record : records) {
            if (record.getScore() == null) {
                continue;
            }

            graded++;
            sum += record.getScore();

            if (record.getScore() >= 5.0) {
                passed++;
            } else {
                failed++;
            }
        }

        Double average = graded == 0 ? null : sum / graded;

        getExtras().setStatistics(
                new ReportStatistics(total, passed, failed, average)
        );
    }
}
