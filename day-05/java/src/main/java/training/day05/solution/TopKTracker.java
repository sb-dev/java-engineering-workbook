package training.day05.solution;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public final class TopKTracker {
    private final int limit;
    private final PriorityQueue<Integer> best = new PriorityQueue<>();

    public TopKTracker(int k) {
        if (k < 0) {
            throw new IllegalArgumentException("k must be non-negative");
        }
        limit = k;
    }

    public void add(int value) {
        if (limit == 0) {
            return;
        }
        if (best.size() < limit) {
            best.offer(value);
        } else if (value > best.element()) {
            best.remove();
            best.offer(value);
        }
    }

    public List<Integer> largest() {
        List<Integer> snapshot = new ArrayList<>(best);
        snapshot.sort(Comparator.reverseOrder());
        return snapshot;
    }
}
