package edu.example.studentperformance;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

/**
 * Sujeto del patrón Observer: registra observadores y les comunica los eventos.
 */
public class AcademicEventPublisher {

    private final List<AcademicObserver> observers =
            new CopyOnWriteArrayList<>();

    public void register(AcademicObserver observer) {
        if (observer != null) {
            observers.add(observer);
        }
    }

    public void unregister(AcademicObserver observer) {
        observers.remove(observer);
    }

    public void publish(AcademicEvent event) {
        if (event == null) {
            return;
        }

        for (AcademicObserver observer : observers) {
            try {
                observer.onEvent(event);
            } catch (RuntimeException exception) {
                System.err.println(
                        "Observer " + observer.getClass().getSimpleName()
                        + " could not handle event " + event.getType()
                        + ": " + exception.getMessage()
                );
            }
        }
    }

    public void publishAll(List<AcademicEvent> events) {
        if (events == null) {
            return;
        }

        for (AcademicEvent event : events) {
            publish(event);
        }
    }
}
