package training.day06.exercise;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.NavigableMap;
import java.util.TreeMap;
import training.day06.common.Event;

/** An ordered event index. Fill in the public methods. */
public final class TimelineIndex {
    private final NavigableMap<Instant, List<Event>> events = new TreeMap<>();

    public void add(Event event) {
        throw new UnsupportedOperationException("Implement add");
    }

    public List<Event> between(Instant startInclusive, Instant endExclusive) {
        throw new UnsupportedOperationException("Implement between");
    }

    public Optional<Event> latestAtOrBefore(Instant timestamp) {
        throw new UnsupportedOperationException("Optional latest-event lookup");
    }
}
