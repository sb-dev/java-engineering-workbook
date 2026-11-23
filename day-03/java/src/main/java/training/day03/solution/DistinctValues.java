package training.day03.solution;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class DistinctValues {
    private DistinctValues() {
    }

    public static List<String> uniqueInFirstSeenOrder(List<String> values) {
        if (values == null) {
            throw new IllegalArgumentException("values must not be null");
        }

        Set<String> seen = new HashSet<>();
        List<String> result = new ArrayList<>();
        for (String value : values) {
            if (value == null) {
                throw new IllegalArgumentException("value must not be null");
            }
            if (seen.add(value)) {
                result.add(value);
            }
        }
        return result;
    }
}
