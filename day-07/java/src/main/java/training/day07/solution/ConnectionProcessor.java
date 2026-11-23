package training.day07.solution;

import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import training.day07.common.Connection;

public final class ConnectionProcessor {
    private ConnectionProcessor() {}

    public static List<Integer> componentCounts(int nodes, List<Connection> connections) {
        if (connections == null) {
            throw new IllegalArgumentException("connections must not be null");
        }
        UnionFind uf = new UnionFind(nodes);
        List<Integer> counts = new ArrayList<>(connections.size());
        for (Connection connection : connections) {
            if (connection == null) {
                throw new IllegalArgumentException("connection must not be null");
            }
            uf.union(connection.a(), connection.b());
            counts.add(uf.components());
        }
        return counts;
    }

    public static OptionalInt firstFullyConnected(int nodes, List<Connection> connections) {
        if (connections == null) {
            throw new IllegalArgumentException("connections must not be null");
        }
        UnionFind uf = new UnionFind(nodes);
        if (nodes <= 1) {
            return OptionalInt.empty();
        }
        int index = 0;
        for (Connection connection : connections) {
            if (connection == null) {
                throw new IllegalArgumentException("connection must not be null");
            }
            uf.union(connection.a(), connection.b());
            if (uf.components() == 1) {
                return OptionalInt.of(index);
            }
            index++;
        }
        return OptionalInt.empty();
    }
}
