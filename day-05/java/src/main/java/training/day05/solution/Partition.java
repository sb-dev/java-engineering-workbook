package training.day05.solution;

public final class Partition {
    private Partition() {
    }

    public static int partition(int[] values, int low, int high) {
        if (values == null || low < 0 || high >= values.length || low > high) {
            throw new IllegalArgumentException("invalid partition range");
        }

        int pivot = values[low];
        int nextSmaller = low + 1;
        for (int current = low + 1; current <= high; current++) {
            if (values[current] < pivot) {
                HeapDrills.swap(values, nextSmaller, current);
                nextSmaller++;
            }
        }
        int pivotIndex = nextSmaller - 1;
        HeapDrills.swap(values, low, pivotIndex);
        return pivotIndex;
    }

    public static void quickSort(int[] values) {
        if (values == null) {
            throw new IllegalArgumentException("values must not be null");
        }
        sortRange(values, 0, values.length - 1);
    }

    private static void sortRange(int[] values, int low, int high) {
        while (low < high) {
            int pivot = partition(values, low, high);
            // Recurse on the smaller side to bound the call stack.
            if (pivot - low < high - pivot) {
                sortRange(values, low, pivot - 1);
                low = pivot + 1;
            } else {
                sortRange(values, pivot + 1, high);
                high = pivot - 1;
            }
        }
    }
}
