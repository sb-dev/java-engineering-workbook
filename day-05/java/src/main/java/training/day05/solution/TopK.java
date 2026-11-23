package training.day05.solution;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.PriorityQueue;

public final class TopK {
    private TopK() {
    }

    public static List<Integer> largestK(int[] values, int k) {
        if (values == null || k < 0 || k > values.length) {
            throw new IllegalArgumentException("invalid values or k");
        }
        if (k == 0) {
            return List.of();
        }

        PriorityQueue<Integer> best = new PriorityQueue<>();
        for (int value : values) {
            if (best.size() < k) {
                best.offer(value);
            } else if (value > best.peek()) {
                best.poll();
                best.offer(value);
            }
        }

        List<Integer> largest = new ArrayList<>(k);
        while (!best.isEmpty()) {
            largest.add(best.poll());
        }
        Collections.reverse(largest);
        return largest;
    }
}
