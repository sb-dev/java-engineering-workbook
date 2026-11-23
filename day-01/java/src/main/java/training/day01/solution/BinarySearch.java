package training.day01.solution;

public final class BinarySearch {
    private BinarySearch() {
    }

    public static int findAny(int[] sortedValues, int target) {
        if (sortedValues == null) {
            throw new IllegalArgumentException("sortedValues must not be null");
        }

        int low = 0;
        int high = sortedValues.length - 1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int value = sortedValues[mid];
            if (value < target) {
                low = mid + 1;
            } else if (value > target) {
                high = mid - 1;
            } else {
                return mid;
            }
        }
        return -1;
    }

    public static int firstIndexOf(int[] sortedValues, int target) {
        if (sortedValues == null) {
            throw new IllegalArgumentException("sortedValues must not be null");
        }

        int low = 0;
        int high = sortedValues.length - 1;
        int firstMatch = -1;
        while (low <= high) {
            int mid = low + (high - low) / 2;
            int value = sortedValues[mid];
            if (value < target) {
                low = mid + 1;
            } else {
                if (value == target) {
                    firstMatch = mid;
                }
                high = mid - 1;
            }
        }
        return firstMatch;
    }
}
