package edu.example.studentperformance;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.NoSuchElementException;

/**
 * Prepara el contexto académico y delega el cálculo en el microservicio Python.
 */
public class PredictionService implements PredictionProvider {

    private final PredictionClient client;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;

    public PredictionService(
            PredictionClient client,
            StudentRepository studentRepository,
            SubjectRepository subjectRepository) {

        this.client = client;
        this.studentRepository = studentRepository;
        this.subjectRepository = subjectRepository;
    }

    @Override
    public PredictionResult predict(
            int studentId,
            long subjectId,
            int courseId,
            String strategy)
            throws IOException, InterruptedException {

        Student student = studentRepository.findById(studentId);

        if (student == null) {
            throw new NoSuchElementException("Student not found");
        }

        Enrollment enrollment = findEnrollment(student, subjectId, courseId);

        if (enrollment == null) {
            throw new NoSuchElementException("Enrollment not found");
        }

        Subject subject = subjectRepository.findById(subjectId);

        if (subject == null) {
            throw new NoSuchElementException("Subject not found");
        }

        List<Double> historicalGrades = collectHistoricalGrades(
                student, subjectId, courseId);

        return client.predict(
                strategy,
                enrollment.getStudyHours(),
                subject.getDifficulty().name(),
                historicalGrades);
    }

    private Enrollment findEnrollment(
            Student student,
            long subjectId,
            int courseId) {

        if (student.getEnrollments() == null) {
            return null;
        }

        for (Enrollment enrollment : student.getEnrollments()) {
            if (enrollment.getSubjectId() != null
                    && enrollment.getSubjectId() == subjectId
                    && enrollment.getCourseId() != null
                    && enrollment.getCourseId() == courseId) {

                return enrollment;
            }
        }

        return null;
    }

    private List<Double> collectHistoricalGrades(
            Student student,
            long subjectId,
            int courseId) {

        List<Double> grades = new ArrayList<>();

        if (student.getEnrollments() == null) {
            return grades;
        }

        for (Enrollment enrollment : student.getEnrollments()) {
            if (enrollment.getGrade() == null) {
                continue;
            }

            boolean isCurrent = enrollment.getSubjectId() != null
                    && enrollment.getSubjectId() == subjectId
                    && enrollment.getCourseId() != null
                    && enrollment.getCourseId() == courseId;

            if (!isCurrent) {
                grades.add(enrollment.getGrade());
            }
        }

        return grades;
    }
}
