package training.day03.solution;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

public final class FrequencyCounter {
    private FrequencyCounter() {
    }

    public static Map<String, Integer> count(List<String> values) {
        if (values == null) {
            throw new IllegalArgumentException("values must not be null");
        }

        Map<String, Integer> counts = new HashMap<>();
        for (String value : values) {
            if (value == null) {
                throw new IllegalArgumentException("value must not be null");
            }
            counts.put(value, counts.getOrDefault(value, 0) + 1);
        }
        return counts;
    }
}
