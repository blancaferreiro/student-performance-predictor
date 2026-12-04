package edu.example.studentperformance;

/**
 * Notificación académica persistida por el observador de notificaciones.
 */
public class Notification {

    private Long id;
    private AcademicEventType type;
    private Integer studentId;
    private String studentName;
    private Long subjectId;
    private String subjectName;
    private Integer courseId;
    private String courseName;
    private Double grade;
    private String description;
    private String createdAt;

    public Notification() {
    }

    public static Notification fromEvent(AcademicEvent event) {
        Notification notification = new Notification();

        notification.setType(event.getType());
        notification.setStudentId(event.getStudentId());
        notification.setStudentName(event.getStudentName());
        notification.setSubjectId(event.getSubjectId());
        notification.setSubjectName(event.getSubjectName());
        notification.setCourseId(event.getCourseId());
        notification.setCourseName(event.getCourseName());
        notification.setGrade(event.getGrade());
        notification.setDescription(event.getDescription());
        notification.setCreatedAt(event.getOccurredAt());

        return notification;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(String createdAt) {
        this.createdAt = createdAt;
    }
}
