package training.day02.solution;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public final class QueueWarmup {
    private QueueWarmup() {
    }

    public static List<String> drainInOrder(String[] values) {
        if (values == null) {
            throw new IllegalArgumentException("values must not be null");
        }
        Deque<String> queue = new ArrayDeque<>();
        for (String value : values) {
            if (value == null) {
                throw new IllegalArgumentException("elements must not be null");
            }
            queue.addLast(value);
        }
        List<String> result = new ArrayList<>(values.length);
        while (!queue.isEmpty()) {
            result.add(queue.removeFirst());
        }
        return result;
    }
}
