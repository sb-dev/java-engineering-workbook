package training.day08.solution.updates;

import java.util.ArrayDeque;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

/** Bounded in-memory history with an atomic reconnect result. */
public final class UpdateLog {
    public record Update(long sequence, String value) { }
    public record Replay(boolean snapshotRequired, long latestSequence,
                         Optional<String> snapshot, List<Update> updates) {
        public Replay {
            snapshot = Objects.requireNonNull(snapshot);
            updates = List.copyOf(updates);
        }
    }

    private final int capacity;
    private final ArrayDeque<Update> updates = new ArrayDeque<>();
    private long latest;

    public UpdateLog(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be positive");
        this.capacity = capacity;
    }

    public synchronized Update append(String value) {
        Objects.requireNonNull(value);
        if (value.isBlank()) throw new IllegalArgumentException("value must not be blank");
        long sequence = Math.incrementExact(latest);
        Update update = new Update(sequence, value);
        updates.addLast(update);
        latest = sequence;
        if (updates.size() > capacity) updates.removeFirst();
        return update;
    }

    public synchronized Replay replay(long afterExclusive) {
        if (afterExclusive < 0 || afterExclusive > latest) throw new IllegalArgumentException("invalid cursor");
        if (updates.isEmpty()) return new Replay(false, 0, Optional.empty(), List.of());
        if (afterExclusive < updates.getFirst().sequence() - 1) {
            return new Replay(true, latest, Optional.of(updates.getLast().value()), List.of());
        }
        List<Update> result = updates.stream().filter(u -> u.sequence() > afterExclusive).toList();
        return new Replay(false, latest, Optional.empty(), result);
    }
}
