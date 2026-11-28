package training.day08.solution.unseen;

import java.util.HashMap;
import java.util.Map;
import java.util.Objects;

/** Process-local reference for the separately revealed component prompt. */
public final class CapacityPool {
    public enum State { ACCEPTED, REJECTED, RELEASED }
    public record Allocation(String requestId, String owner, int units, State state) { }
    private final Map<String, Allocation> allocations = new HashMap<>();
    private int available;

    public CapacityPool(int capacity) {
        if (capacity <= 0) throw new IllegalArgumentException("capacity must be positive");
        available = capacity;
    }

    public synchronized Allocation acquire(String requestId, String owner, int units) {
        text(requestId); text(owner);
        if (units <= 0) throw new IllegalArgumentException("units must be positive");
        Allocation old = allocations.get(requestId);
        if (old != null) {
            if (!old.owner().equals(owner) || old.units() != units) throw new IllegalArgumentException("request ID conflict");
            return old;
        }
        State state = units <= available ? State.ACCEPTED : State.REJECTED;
        Allocation result = new Allocation(requestId, owner, units, state);
        if (state == State.ACCEPTED) available -= units;
        allocations.put(requestId, result);
        return result;
    }

    public synchronized Allocation release(String requestId) {
        text(requestId);
        Allocation old = allocations.get(requestId);
        if (old == null) throw new IllegalArgumentException("unknown request");
        if (old.state() != State.ACCEPTED) return old;
        Allocation result = new Allocation(old.requestId(), old.owner(), old.units(), State.RELEASED);
        available += old.units();
        allocations.put(requestId, result);
        return result;
    }

    public synchronized int available() { return available; }

    private static void text(String value) {
        Objects.requireNonNull(value);
        if (value.isBlank()) throw new IllegalArgumentException("blank value");
    }
}
