package edu.example.studentperformance;

import java.util.ArrayList;
import java.util.List;


/**
 * Representa los datos de un estudiante, incluidas sus matrículas.
 */
public class Student {
    private int id;
    private String name;
    private double studyHours;
    private List<Enrollment> enrollments;

    public Student() {
        // enrollments queda a null a propósito: así se distingue "no enviado" de "lista vacía".
    }

    public Student(int id, String name, double studyHours) {
        this.id = id;
        this.name = validateName(name);
        this.studyHours = validateStudyHours(studyHours);
        this.enrollments = new ArrayList<>();
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = validateName(name);
    }

    public double getStudyHours() {
        return studyHours;
    }

    public void setStudyHours(double studyHours) {
        this.studyHours = validateStudyHours(studyHours);
    }

    public List<Enrollment> getEnrollments() {
        return enrollments;
    }

    public void setEnrollments(List<Enrollment> enrollments) {
        this.enrollments = enrollments != null
                ? enrollments
                : new ArrayList<>();
    }

    private static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Student name is required");
        }
        return name;
    }

    private static double validateStudyHours(double studyHours) {
        if (!Double.isFinite(studyHours) || studyHours < 0) {
            throw new IllegalArgumentException("Study hours must be a non-negative number");
        }
        return studyHours;
    }
}
