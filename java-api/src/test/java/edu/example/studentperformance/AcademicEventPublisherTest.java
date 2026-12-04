package edu.example.studentperformance;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class AcademicEventPublisherTest {

    @Test
    void notifiesEveryRegisteredObserver() {
        AcademicEventPublisher publisher = new AcademicEventPublisher();
        RecordingObserver first = new RecordingObserver();
        RecordingObserver second = new RecordingObserver();

        publisher.register(first);
        publisher.register(second);

        publisher.publish(event());

        assertEquals(1, first.events.size());
        assertEquals(1, second.events.size());
    }

    @Test
    void failingObserverDoesNotPreventOtherObservers() {
        AcademicEventPublisher publisher = new AcademicEventPublisher();
        RecordingObserver first = new RecordingObserver();
        RecordingObserver last = new RecordingObserver();

        publisher.register(first);
        publisher.register(event -> {
            throw new IllegalStateException("observer failure");
        });
        publisher.register(last);

        publisher.publish(event());

        assertEquals(1, first.events.size());
        assertEquals(1, last.events.size());
    }

    @Test
    void unregisteredObserverReceivesNoMoreEvents() {
        AcademicEventPublisher publisher = new AcademicEventPublisher();
        RecordingObserver observer = new RecordingObserver();

        publisher.register(observer);
        publisher.publish(event());
        publisher.unregister(observer);
        publisher.publish(event());

        assertEquals(1, observer.events.size());
    }

    private AcademicEvent event() {
        return new AcademicEvent(
                AcademicEventType.GRADE_REGISTERED,
                1,
                "Ana",
                1L,
                "Algoritmos",
                1,
                "2025-2026",
                8.5,
                "Grade registered",
                "2026-12-04 10:00:00"
        );
    }

    private static class RecordingObserver implements AcademicObserver {

        private final List<AcademicEvent> events = new ArrayList<>();

        @Override
        public void onEvent(AcademicEvent event) {
            events.add(event);
        }
    }
}
