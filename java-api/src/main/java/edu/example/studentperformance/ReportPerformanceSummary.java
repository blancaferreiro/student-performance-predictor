package edu.example.studentperformance;

public class ReportPerformanceSummary {

    private final String bestSubject;
    private final Double bestGrade;
    private final String worstSubject;
    private final Double worstGrade;
    private final int courseCount;
    private final String message;

    public ReportPerformanceSummary(
            String bestSubject,
            Double bestGrade,
            String worstSubject,
            Double worstGrade,
            int courseCount,
            String message) {
        this.bestSubject = bestSubject;
        this.bestGrade = bestGrade;
        this.worstSubject = worstSubject;
        this.worstGrade = worstGrade;
        this.courseCount = courseCount;
        this.message = message;
    }

    public String getBestSubject() {
        return bestSubject;
    }

    public Double getBestGrade() {
        return bestGrade;
    }

    public String getWorstSubject() {
        return worstSubject;
    }

    public Double getWorstGrade() {
        return worstGrade;
    }

    public int getCourseCount() {
        return courseCount;
    }

    public String getMessage() {
        return message;
    }
}
