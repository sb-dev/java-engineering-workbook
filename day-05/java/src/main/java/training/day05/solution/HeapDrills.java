package training.day05.solution;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.PriorityQueue;

public final class HeapDrills {
    private HeapDrills() {
    }

    public static List<Integer> ascending(int[] values) {
        return drain(values, new PriorityQueue<>());
    }

    public static List<Integer> descending(int[] values) {
        return drain(values, new PriorityQueue<>(Comparator.reverseOrder()));
    }

    private static List<Integer> drain(int[] values, PriorityQueue<Integer> queue) {
        if (values == null) {
            throw new IllegalArgumentException("values must not be null");
        }
        for (int value : values) {
            queue.offer(value);
        }
        List<Integer> result = new ArrayList<>(values.length);
        while (!queue.isEmpty()) {
            result.add(queue.poll());
        }
        return result;
    }

    public static void swap(int[] values, int left, int right) {
        if (values == null || left < 0 || right < 0
                || left >= values.length || right >= values.length) {
            throw new IllegalArgumentException("invalid swap indices");
        }
        int temporary = values[left];
        values[left] = values[right];
        values[right] = temporary;
    }
}
