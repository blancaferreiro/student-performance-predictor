package edu.example.studentperformance;

/**
 * Representa la matrícula de un estudiante en una asignatura
 * durante un curso académico.
 */
public class Enrollment {

    private Integer studentId;
    private Long subjectId;
    private Integer courseId;
    private double studyHours;
    private String course;
    private String academicYear;
    private Double grade;

    /**
     * Constructor vacío necesario para Gson.
     */
    public Enrollment() {
    }

    /**
     * Constructor completo de una matrícula.
     */
    public Enrollment(Long subjectId, Integer courseId,
                      double studyHours, Double grade) {
        this.subjectId = subjectId;
        this.courseId = courseId;
        this.studyHours = validateStudyHours(studyHours);
        this.grade = validateGrade(grade);
    }

    public Enrollment(
            Long subjectId,
            double studyHours,
            String course,
            String academicYear,
            Double grade) {
        this.subjectId = subjectId;
        this.studyHours = validateStudyHours(studyHours);
        this.course = course;
        this.academicYear = academicYear;
        this.grade = validateGrade(grade);
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public Integer getCourseId() {
        return courseId;
    }

    public void setCourseId(Integer courseId) {
        this.courseId = courseId;
    }

    public double getStudyHours() {
        return studyHours;
    }

    public void setStudyHours(double studyHours) {
        this.studyHours = validateStudyHours(studyHours);
    }

    public String getCourse() {
        return course;
    }

    public void setCourse(String course) {
        this.course = course;
    }

    public String getAcademicYear() {
        return academicYear;
    }

    public void setAcademicYear(String academicYear) {
        this.academicYear = academicYear;
    }

    public Double getGrade() {
        return grade;
    }

    public void setGrade(Double grade) {
        this.grade = validateGrade(grade);
    }

    private static double validateStudyHours(double studyHours) {
        if (!Double.isFinite(studyHours) || studyHours < 0) {
            throw new IllegalArgumentException(
                    "Study hours must be a non-negative number");
        }
        return studyHours;
    }

    private static Double validateGrade(Double grade) {
        if (grade != null
                && (!Double.isFinite(grade) || grade < 0 || grade > 10)) {
            throw new IllegalArgumentException("Grade must be between 0 and 10");
        }
        return grade;
    }
}
