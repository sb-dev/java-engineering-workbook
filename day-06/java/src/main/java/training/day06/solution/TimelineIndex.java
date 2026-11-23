package training.day06.solution;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.NavigableMap;
import java.util.TreeMap;
import training.day06.common.Event;

/** Indexes every event occurrence; timestamp ties retain insertion order. */
public final class TimelineIndex {
    private final NavigableMap<Instant, List<Event>> events = new TreeMap<>();

    public void add(Event event) {
        if (event == null || event.id() == null || event.timestamp() == null || event.payload() == null) {
            throw new IllegalArgumentException("event and its fields must not be null");
        }
        events.computeIfAbsent(event.timestamp(), ignored -> new ArrayList<>()).add(event);
    }

    public List<Event> between(Instant startInclusive, Instant endExclusive) {
        if (startInclusive == null || endExclusive == null || startInclusive.isAfter(endExclusive)) {
            throw new IllegalArgumentException("range bounds must be non-null and ordered");
        }
        List<Event> result = new ArrayList<>();
        if (startInclusive.equals(endExclusive)) {
            return result;
        }
        for (List<Event> sameTime : events.subMap(startInclusive, true, endExclusive, false).values()) {
            result.addAll(sameTime);
        }
        return result;
    }

    /** Optional exercise: for a tie, return the most recently inserted event. */
    public java.util.Optional<Event> latestAtOrBefore(Instant timestamp) {
        if (timestamp == null) {
            throw new IllegalArgumentException("timestamp must not be null");
        }
        var entry = events.floorEntry(timestamp);
        if (entry == null) {
            return java.util.Optional.empty();
        }
        List<Event> tied = entry.getValue();
        return java.util.Optional.of(tied.get(tied.size() - 1));
    }
}
