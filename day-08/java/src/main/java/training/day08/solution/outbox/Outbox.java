package training.day08.solution.outbox;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

/** A process-local model. No data survives process exit. */
public final class Outbox {
    public enum State { PENDING, DELIVERED, EXPIRED }
    public record Event(String id, String aggregateId, String payload,
                        Instant acceptedAt, Instant expiresAt, Instant nextAttemptAt,
                        int failures, State state) { }

    private final Clock clock;
    private final Duration ttl;
    private final Duration retryDelay;
    private final Map<String, Event> events = new LinkedHashMap<>();
    private final Map<String, String> business = new LinkedHashMap<>();

    public Outbox(Clock clock, Duration ttl, Duration retryDelay) {
        this.clock = Objects.requireNonNull(clock);
        this.ttl = positive(ttl);
        this.retryDelay = positive(retryDelay);
    }

    public synchronized Event accept(String eventId, String aggregateId, String payload) {
        text(eventId); text(aggregateId); text(payload);
        Event old = events.get(eventId);
        if (old != null) {
            if (!old.aggregateId().equals(aggregateId) || !old.payload().equals(payload)) {
                throw new IllegalArgumentException("event ID reused with different data");
            }
            return refresh(old, clock.instant());
        }
        Instant now = clock.instant();
        Event event = new Event(eventId, aggregateId, payload, now, now.plus(ttl), now, 0, State.PENDING);
        // The same monitor protects both changes. This is not a durable transaction.
        business.put(aggregateId, payload);
        events.put(eventId, event);
        return event;
    }

    public synchronized Optional<String> businessState(String aggregateId) {
        text(aggregateId);
        return Optional.ofNullable(business.get(aggregateId));
    }

    public synchronized List<Event> ready(int limit) {
        if (limit <= 0) throw new IllegalArgumentException("limit must be positive");
        Instant now = clock.instant();
        List<Event> result = new ArrayList<>();
        for (Event old : List.copyOf(events.values())) {
            Event event = refresh(old, now);
            if (result.size() < limit && event.state() == State.PENDING && !now.isBefore(event.nextAttemptAt())) {
                result.add(event);
            }
        }
        return List.copyOf(result);
    }

    public synchronized Event retryLater(String eventId) {
        Event event = refresh(required(eventId), clock.instant());
        if (event.state() != State.PENDING) return event;
        Event retry = new Event(event.id(), event.aggregateId(), event.payload(), event.acceptedAt(),
                event.expiresAt(), clock.instant().plus(retryDelay), Math.incrementExact(event.failures()), State.PENDING);
        events.put(eventId, retry);
        return retry;
    }

    /** Records transport delivery only. It does not prove receiver processing. */
    public synchronized Event acknowledgeDelivery(String eventId) {
        Event event = refresh(required(eventId), clock.instant());
        if (event.state() != State.PENDING) return event;
        Event delivered = new Event(event.id(), event.aggregateId(), event.payload(), event.acceptedAt(),
                event.expiresAt(), event.nextAttemptAt(), event.failures(), State.DELIVERED);
        events.put(eventId, delivered);
        return delivered;
    }

    private Event required(String id) {
        text(id);
        Event event = events.get(id);
        if (event == null) throw new IllegalArgumentException("unknown event");
        return event;
    }

    private Event refresh(Event event, Instant now) {
        if (event.state() != State.PENDING || now.isBefore(event.expiresAt())) return event;
        Event expired = new Event(event.id(), event.aggregateId(), event.payload(), event.acceptedAt(),
                event.expiresAt(), event.nextAttemptAt(), event.failures(), State.EXPIRED);
        events.put(event.id(), expired);
        return expired;
    }

    private static Duration positive(Duration value) {
        Objects.requireNonNull(value);
        if (value.isNegative() || value.isZero()) throw new IllegalArgumentException("duration must be positive");
        return value;
    }

    private static void text(String value) {
        Objects.requireNonNull(value);
        if (value.isBlank()) throw new IllegalArgumentException("blank value");
    }

    /** Explicit receiver processing, separate from the sender's delivery record. */
    public static final class Receiver {
        private final Map<String, Event> processed = new LinkedHashMap<>();

        public synchronized boolean process(Event event) {
            Objects.requireNonNull(event);
            text(event.id()); text(event.aggregateId()); text(event.payload());
            Event old = processed.get(event.id());
            if (old != null) {
                if (!old.aggregateId().equals(event.aggregateId()) || !old.payload().equals(event.payload())) {
                    throw new IllegalArgumentException("event ID conflict");
                }
                return false;
            }
            processed.put(event.id(), event);
            return true;
        }

        public synchronized int processedCount() { return processed.size(); }
    }
}
