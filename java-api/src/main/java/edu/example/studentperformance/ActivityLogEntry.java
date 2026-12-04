package edu.example.studentperformance;

/**
 * Entrada del historial de actividad académica.
 */
public class ActivityLogEntry {

    private Long id;
    private AcademicEventType type;
    private Integer studentId;
    private String studentName;
    private String description;
    private String createdAt;

    public ActivityLogEntry() {
    }

    public static ActivityLogEntry fromEvent(AcademicEvent event) {
        ActivityLogEntry entry = new ActivityLogEntry();

        entry.setType(event.getType());
        entry.setStudentId(event.getStudentId());
        entry.setStudentName(event.getStudentName());
        entry.setDescription(event.getDescription());
        entry.setCreatedAt(event.getOccurredAt());

        return entry;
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
