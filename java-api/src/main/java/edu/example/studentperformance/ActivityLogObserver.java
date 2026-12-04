package edu.example.studentperformance;

/**
 * Observador que mantiene un historial de actividad académica en MySQL.
 */
public class ActivityLogObserver implements AcademicObserver {

    private final ActivityLogRepository repository;

    public ActivityLogObserver(ActivityLogRepository repository) {
        this.repository = repository;
    }

    @Override
    public void onEvent(AcademicEvent event) {
        repository.create(ActivityLogEntry.fromEvent(event));
    }
}
