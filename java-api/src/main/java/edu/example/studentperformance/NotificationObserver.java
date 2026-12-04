package edu.example.studentperformance;

/**
 * Observador que persiste las notificaciones académicas en MySQL.
 */
public class NotificationObserver implements AcademicObserver {

    private final NotificationRepository repository;

    public NotificationObserver(NotificationRepository repository) {
        this.repository = repository;
    }

    @Override
    public void onEvent(AcademicEvent event) {
        repository.create(Notification.fromEvent(event));
    }
}
