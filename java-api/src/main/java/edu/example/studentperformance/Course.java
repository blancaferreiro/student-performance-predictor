package edu.example.studentperformance;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Curso académico registrado en la aplicación (HU-01).
 * Las fechas se representan en formato ISO "YYYY-MM-DD" para compatibilidad directa con Gson y HTML date inputs.
 */
public class Course {
    private int id;
    private String name;
    private String startDate;
    private String endDate;

    public Course() {
    }

    public Course(int id, String name, String startDate, String endDate) {
        this.id = id;
        this.name = validateName(name);
        this.startDate = validateDate(startDate, "Start date");
        this.endDate = validateDate(endDate, "End date");
        validateRange();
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

    public String getStartDate() {
        return startDate;
    }

    public void setStartDate(String startDate) {
        this.startDate = validateDate(startDate, "Start date");
        validateRange();
    }

    public String getEndDate() {
        return endDate;
    }

    public void setEndDate(String endDate) {
        this.endDate = validateDate(endDate, "End date");
        validateRange();
    }

    private void validateRange() {
        if (startDate == null || endDate == null) {
            return;
        }

        LocalDate start = LocalDate.parse(startDate);
        LocalDate end = LocalDate.parse(endDate);

        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("End date must be after start date");
        }
    }

    private static String validateName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Course name is required");
        }
        return name;
    }

    private static String validateDate(String value, String label) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException(label + " is required");
        }

        try {
            return LocalDate.parse(value.trim()).toString();
        } catch (DateTimeParseException exception) {
            throw new IllegalArgumentException(
                    "Dates must follow the YYYY-MM-DD format", exception);
        }
    }
}
