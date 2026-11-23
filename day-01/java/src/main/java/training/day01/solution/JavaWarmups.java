package training.day01.solution;

public final class JavaWarmups {
    private JavaWarmups() {
    }

    public static int countAtLeast(int[] values, int threshold) {
        if (values == null) {
            throw new IllegalArgumentException("values must not be null");
        }

        int count = 0;
        for (int value : values) {
            if (value >= threshold) {
                count++;
            }
        }
        return count;
    }

    public static String joinWithComma(int[] values) {
        if (values == null) {
            throw new IllegalArgumentException("values must not be null");
        }

        StringBuilder result = new StringBuilder();
        for (int index = 0; index < values.length; index++) {
            if (index > 0) {
                result.append(',');
            }
            result.append(values[index]);
        }
        return result.toString();
    }

    public static int requireNonNegative(int value) {
        if (value < 0) {
            throw new IllegalArgumentException("value must be non-negative");
        }
        return value;
    }
}
