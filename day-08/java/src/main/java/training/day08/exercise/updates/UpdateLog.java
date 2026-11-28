package training.day08.exercise.updates;

import java.util.List;
import java.util.Objects;
import java.util.Optional;

public final class UpdateLog {
    public record Update(long sequence, String value) { }
    public record Replay(boolean snapshotRequired, long latestSequence,
                         Optional<String> snapshot, List<Update> updates) {
        public Replay {
            snapshot = Objects.requireNonNull(snapshot);
            updates = List.copyOf(updates);
        }
    }
    public UpdateLog(int capacity) {
        throw new UnsupportedOperationException("TODO B05");
    }
    public Update append(String value) {
        throw new UnsupportedOperationException("TODO B05");
    }
    public Replay replay(long afterExclusive) {
        throw new UnsupportedOperationException("TODO B05");
    }
}
