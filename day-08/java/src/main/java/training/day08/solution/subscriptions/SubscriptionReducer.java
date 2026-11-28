package training.day08.solution.subscriptions;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

public final class SubscriptionReducer {
    public enum Status { ACTIVE, CANCELLED }
    public enum Outcome { APPLIED, DUPLICATE, STALE }
    public record Event(String eventId, String subscriptionId, long version, Status status) {}
    public record State(long version, Status status) {}
    private final Map<String, Event> seen = new HashMap<>();
    private final Map<String, State> states = new HashMap<>();

    public SubscriptionReducer(Map<String, State> initial) {
        if (initial == null) throw new IllegalArgumentException("initial subscriptions required");
        initial.forEach((id, state) -> {
            text(id);
            if (state == null || state.version() < 0 || state.status() == null)
                throw new IllegalArgumentException("invalid initial subscription");
            states.put(id, state);
        });
    }

    public synchronized Outcome apply(Event event) {
        if (event == null) throw new IllegalArgumentException("event required");
        text(event.eventId()); text(event.subscriptionId());
        if (event.version() <= 0 || event.status() == null) throw new IllegalArgumentException("invalid event");
        if (!states.containsKey(event.subscriptionId())) throw new IllegalArgumentException("unknown subscription");
        Event priorEvent = seen.get(event.eventId());
        if (priorEvent != null) {
            if (!priorEvent.equals(event)) throw new IllegalArgumentException("event ID conflict");
            return Outcome.DUPLICATE;
        }
        State priorState = states.get(event.subscriptionId());
        if (priorState != null && priorState.version() == event.version() && priorState.status() != event.status()) {
            throw new IllegalArgumentException("current version has conflicting state");
        }
        boolean newer = priorState == null || event.version() > priorState.version();
        if (newer) states.put(event.subscriptionId(), new State(event.version(), event.status()));
        seen.put(event.eventId(), event);
        return newer ? Outcome.APPLIED : Outcome.STALE;
    }

    public synchronized Optional<State> state(String subscriptionId) {
        text(subscriptionId);
        return Optional.ofNullable(states.get(subscriptionId));
    }
    private static void text(String value) {
        if (value == null || value.isBlank()) throw new IllegalArgumentException("non-blank ID required");
    }
}
