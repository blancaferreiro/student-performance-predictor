package edu.example.studentperformance;

public class ReportStatistics {

    private final int totalEnrollments;
    private final int passed;
    private final int failed;
    private final Double average;

    public ReportStatistics(int totalEnrollments, int passed, int failed, Double average) {
        this.totalEnrollments = totalEnrollments;
        this.passed = passed;
        this.failed = failed;
        this.average = average;
    }

    public int getTotalEnrollments() {
        return totalEnrollments;
    }

    public int getPassed() {
        return passed;
    }

    public int getFailed() {
        return failed;
    }

    public Double getAverage() {
        return average;
    }
}
