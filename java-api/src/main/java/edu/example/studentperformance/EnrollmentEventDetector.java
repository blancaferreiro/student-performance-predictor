package edu.example.studentperformance;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;

/**
 * Compara el estado anterior y posterior de las matrículas para decidir
 * qué acontecimientos académicos deben notificarse.
 */
public final class EnrollmentEventDetector {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private EnrollmentEventDetector() {
    }

    public static List<AcademicEvent> detect(
            Student student,
            List<Enrollment> before,
            List<Enrollment> after,
            Function<Long, String> subjectNameResolver,
            Function<Integer, String> courseNameResolver) {

        List<AcademicEvent> events = new ArrayList<>();

        if (student == null || after == null || after.isEmpty()) {
            return events;
        }

        Map<String, Enrollment> previous = index(before);

        for (Enrollment enrollment : after) {
            if (enrollment == null) {
                continue;
            }

            Enrollment oldEnrollment = previous.get(key(enrollment));

            String subjectName = resolveSubjectName(
                    enrollment.getSubjectId(), subjectNameResolver);
            String courseName = resolveCourseName(
                    enrollment.getCourseId(), courseNameResolver);

            if (oldEnrollment == null) {
                events.add(created(
                        student, enrollment, subjectName, courseName));

                if (enrollment.getGrade() != null) {
                    events.add(gradeRegistered(
                            student, enrollment, subjectName, courseName));
                }

                continue;
            }

            Double oldGrade = oldEnrollment.getGrade();
            Double newGrade = enrollment.getGrade();

            if (oldGrade == null && newGrade != null) {
                events.add(gradeRegistered(
                        student, enrollment, subjectName, courseName));

            } else if (oldGrade != null
                    && newGrade != null
                    && Double.compare(oldGrade, newGrade) != 0) {
                events.add(gradeUpdated(
                        student, enrollment, subjectName, courseName,
                        oldGrade, newGrade));
            }
        }

        return events;
    }

    private static AcademicEvent created(
            Student student,
            Enrollment enrollment,
            String subjectName,
            String courseName) {

        String description = "New enrollment in " + subjectName
                + " (" + courseName + ")"
                + gradeSuffix(enrollment.getGrade())
                + " for " + studentName(student) + ".";

        return build(
                AcademicEventType.ENROLLMENT_CREATED,
                student,
                enrollment,
                subjectName,
                courseName,
                enrollment.getGrade(),
                description
        );
    }

    private static AcademicEvent gradeRegistered(
            Student student,
            Enrollment enrollment,
            String subjectName,
            String courseName) {

        String description = "Grade " + formatGrade(enrollment.getGrade())
                + " registered for " + studentName(student)
                + " in " + subjectName + " (" + courseName + ").";

        return build(
                AcademicEventType.GRADE_REGISTERED,
                student,
                enrollment,
                subjectName,
                courseName,
                enrollment.getGrade(),
                description
        );
    }

    private static AcademicEvent gradeUpdated(
            Student student,
            Enrollment enrollment,
            String subjectName,
            String courseName,
            Double oldGrade,
            Double newGrade) {

        String description = "Grade updated from " + formatGrade(oldGrade)
                + " to " + formatGrade(newGrade)
                + " for " + studentName(student)
                + " in " + subjectName + " (" + courseName + ").";

        return build(
                AcademicEventType.GRADE_UPDATED,
                student,
                enrollment,
                subjectName,
                courseName,
                newGrade,
                description
        );
    }

    private static AcademicEvent build(
            AcademicEventType type,
            Student student,
            Enrollment enrollment,
            String subjectName,
            String courseName,
            Double grade,
            String description) {

        return new AcademicEvent(
                type,
                student.getId(),
                studentName(student),
                enrollment.getSubjectId(),
                subjectName,
                enrollment.getCourseId(),
                courseName,
                grade,
                description,
                LocalDateTime.now().format(DATE_FORMAT)
        );
    }

    private static Map<String, Enrollment> index(List<Enrollment> enrollments) {
        Map<String, Enrollment> index = new HashMap<>();

        if (enrollments == null) {
            return index;
        }

        for (Enrollment enrollment : enrollments) {
            if (enrollment != null) {
                index.put(key(enrollment), enrollment);
            }
        }

        return index;
    }

    private static String key(Enrollment enrollment) {
        return enrollment.getSubjectId() + "-" + enrollment.getCourseId();
    }

    private static String resolveSubjectName(
            Long subjectId,
            Function<Long, String> resolver) {

        String name = resolver == null || subjectId == null
                ? null
                : resolver.apply(subjectId);

        return name == null || name.isBlank()
                ? "subject " + subjectId
                : name;
    }

    private static String resolveCourseName(
            Integer courseId,
            Function<Integer, String> resolver) {

        String name = resolver == null || courseId == null
                ? null
                : resolver.apply(courseId);

        return name == null || name.isBlank()
                ? "course " + courseId
                : name;
    }

    private static String studentName(Student student) {
        return student.getName() == null || student.getName().isBlank()
                ? "student " + student.getId()
                : student.getName();
    }

    private static String gradeSuffix(Double grade) {
        return grade == null ? "" : " with grade " + formatGrade(grade);
    }

    private static String formatGrade(Double grade) {
        return grade == null ? "none" : String.valueOf(grade);
    }
}
