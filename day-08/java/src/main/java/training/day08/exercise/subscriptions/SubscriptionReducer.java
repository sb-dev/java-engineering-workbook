package training.day08.exercise.subscriptions;

import java.util.Optional;
import java.util.Map;

public final class SubscriptionReducer {
    public enum Status { ACTIVE, CANCELLED }
    public enum Outcome { APPLIED, DUPLICATE, STALE }
    public record Event(String eventId, String subscriptionId, long version, Status status) {}
    public record State(long version, Status status) {}

    public SubscriptionReducer(Map<String, State> initial) { /* TODO */ }

    public Outcome apply(Event event) { throw new UnsupportedOperationException("TODO"); }
    public Optional<State> state(String subscriptionId) { throw new UnsupportedOperationException("TODO"); }
}
