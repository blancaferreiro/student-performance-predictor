package edu.example.studentperformance;

import java.util.List;

/**
 * Consulta de las notificaciones académicas persistidas.
 */
public class NotificationService {

    private final NotificationRepository repository;

    public NotificationService(NotificationRepository repository) {
        this.repository = repository;
    }

    public List<Notification> getAllNotifications() {
        return repository.findAll();
    }
}
