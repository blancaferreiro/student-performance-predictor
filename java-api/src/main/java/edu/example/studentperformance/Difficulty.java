package edu.example.studentperformance;

import java.util.Locale;

/**
 * Niveles de dificultad permitidos para una asignatura.
 * Los nombres coinciden con el ENUM de MySQL y con los valores del formulario.
 */
public enum Difficulty {
    EASY,
    MEDIUM,
    HARD;

    /**
     * Convierte un texto (sin distinguir mayúsculas) en una dificultad válida.
     */
    public static Difficulty from(String value) {
        if (value == null || value.trim().isEmpty()) {
            throw new IllegalArgumentException("Difficulty must be EASY, MEDIUM or HARD");
        }

        try {
            return Difficulty.valueOf(value.trim().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Difficulty must be EASY, MEDIUM or HARD", exception);
        }
    }
}
