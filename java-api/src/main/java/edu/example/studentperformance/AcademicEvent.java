package edu.example.studentperformance;

/**
 * Acontecimiento académico que se comunica a los observadores.
 */
public class AcademicEvent {

    private AcademicEventType type;
    private Integer studentId;
    private String studentName;
    private Long subjectId;
    private String subjectName;
    private Integer courseId;
    private String courseName;
    private Double grade;
    private String description;
    private String occurredAt;

    public AcademicEvent() {
    }

    public AcademicEvent(
            AcademicEventType type,
            Integer studentId,
            String studentName,
            Long subjectId,
            String subjectName,
            Integer courseId,
            String courseName,
            Double grade,
            String description,
            String occurredAt) {

        this.type = type;
        this.studentId = studentId;
        this.studentName = studentName;
        this.subjectId = subjectId;
        this.subjectName = subjectName;
        this.courseId = courseId;
        this.courseName = courseName;
        this.grade = grade;
        this.description = description;
        this.occurredAt = occurredAt;
    }

    public AcademicEventType getType() {
        return type;
    }

    public void setType(AcademicEventType type) {
        this.type = type;
    }

    public Integer getStudentId() {
        return studentId;
    }

    public void setStudentId(Integer studentId) {
        this.studentId = studentId;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public Long getSubjectId() {
        return subjectId;
    }

    public void setSubjectId(Long subjectId) {
        this.subjectId = subjectId;
    }

    public String getSubjectName() {
        return subjectName;
    }

    public void setSubjectName(String subjectName) {
        this.subjectName = subjectName;
    }

    public Integer getCourseId() {
        return courseId;
    }

    public void setCourseId(Integer courseId) {
        this.courseId = courseId;
    }

    public String getCourseName() {
        return courseName;
    }

    public void setCourseName(String courseName) {
        this.courseName = courseName;
    }

    public Double getGrade() {
        return grade;
    }

    public void setGrade(Double grade) {
        this.grade = grade;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getOccurredAt() {
        return occurredAt;
    }

    public void setOccurredAt(String occurredAt) {
        this.occurredAt = occurredAt;
    }
}
