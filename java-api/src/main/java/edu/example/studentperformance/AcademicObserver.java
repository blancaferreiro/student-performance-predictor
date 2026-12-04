package edu.example.studentperformance;

/**
 * Contrato común de los observadores de acontecimientos académicos.
 */
public interface AcademicObserver {

    void onEvent(AcademicEvent event);
}
