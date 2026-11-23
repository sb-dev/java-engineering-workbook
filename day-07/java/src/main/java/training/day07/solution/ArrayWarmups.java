package training.day07.solution;

public final class ArrayWarmups {
    private ArrayWarmups() {}

    public static int[] initializeParents(int n) {
        if (n < 0) {
            throw new IllegalArgumentException("n must be non-negative");
        }
        int[] parents = new int[n];
        for (int i = 0; i < n; i++) {
            parents[i] = i;
        }
        return parents;
    }

    public static int countMatches(int[] values, int target) {
        if (values == null) {
            throw new IllegalArgumentException("values must not be null");
        }
        int matches = 0;
        for (int value : values) {
            if (value == target) {
                matches++;
            }
        }
        return matches;
    }
}
