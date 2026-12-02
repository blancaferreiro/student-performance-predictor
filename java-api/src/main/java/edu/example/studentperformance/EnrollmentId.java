
package edu.example.studentperformance;

public record EnrollmentId(
        Integer studentId,
        Long subjectId,
        Integer courseId
) {
}
