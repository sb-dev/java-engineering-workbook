package training.day07.exercise;

import java.util.List;
import java.util.OptionalInt;
import training.day07.common.Connection;

/** Use your UnionFind to process connections in arrival order. */
public final class ConnectionProcessor {
    private ConnectionProcessor() {}

    public static List<Integer> componentCounts(int nodes, List<Connection> connections) {
        // TODO: validate the list and its elements, apply each union, then append the count.
        throw new UnsupportedOperationException("Implement componentCounts");
    }

    /** Optional extension: zero-based index of the first connection to complete connectivity. */
    public static OptionalInt firstFullyConnected(int nodes, List<Connection> connections) {
        // TODO: n <= 1 is connected before any event; return OptionalInt.empty().
        throw new UnsupportedOperationException("Implement firstFullyConnected");
    }
}
