package edu.example.studentperformance;

public class ReportRecord {
    private final String subject;
    private final String course;
    private final String academicYear;
    private final Double score;
    private final Long subjectId;
    private final Integer courseId;
    private final double studyHours;

    public ReportRecord(String subject, String course, String academicYear, Double score) {
        this(subject, course, academicYear, score, null, null, 0);
    }

    public ReportRecord(
            String subject,
            String course,
            String academicYear,
            Double score,
            Long subjectId,
            Integer courseId,
            double studyHours) {
        this.subject = subject;
        this.course = course;
        this.academicYear = academicYear;
        this.score = score;
        this.subjectId = subjectId;
        this.courseId = courseId;
        this.studyHours = studyHours;
    }

    public String getSubject() {
        return subject;
    }

    public String getCourse() {
        return course;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public Double getScore() {
        return score;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public Integer getCourseId() {
        return courseId;
    }

    public double getStudyHours() {
        return studyHours;
    }
}
