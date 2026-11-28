package training.day08.exercise.outbox;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Optional;

public final class Outbox {
    public enum State { PENDING, DELIVERED, EXPIRED }
    public record Event(String id, String aggregateId, String payload,
                        Instant acceptedAt, Instant expiresAt, Instant nextAttemptAt,
                        int failures, State state) { }

    public Outbox(Clock clock, Duration ttl, Duration retryDelay) {
        throw new UnsupportedOperationException("TODO B04");
    }
    public Event accept(String eventId, String aggregateId, String payload) {
        throw new UnsupportedOperationException("TODO B04");
    }
    public Optional<String> businessState(String aggregateId) {
        throw new UnsupportedOperationException("TODO B04");
    }
    public List<Event> ready(int limit) {
        throw new UnsupportedOperationException("TODO B04");
    }
    public Event retryLater(String eventId) {
        throw new UnsupportedOperationException("TODO B04");
    }
    public Event acknowledgeDelivery(String eventId) {
        throw new UnsupportedOperationException("TODO B04");
    }
    public static final class Receiver {
        public boolean process(Event event) {
            throw new UnsupportedOperationException("TODO B04");
        }
        public int processedCount() {
            throw new UnsupportedOperationException("TODO B04");
        }
    }
}
