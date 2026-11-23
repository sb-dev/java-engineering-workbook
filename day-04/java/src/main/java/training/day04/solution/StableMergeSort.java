package training.day04.solution;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.RandomAccess;

public final class StableMergeSort {
    private StableMergeSort() {
    }

    public static <T> List<T> mergeSorted(
            List<T> left, List<T> right, Comparator<? super T> comparator) {
        validate(left, comparator);
        validate(right, comparator);

        left = indexed(left);
        right = indexed(right);
        List<T> result = new ArrayList<>(left.size() + right.size());
        int i = 0;
        int j = 0;
        while (i < left.size() && j < right.size()) {
            if (comparator.compare(left.get(i), right.get(j)) <= 0) {
                result.add(left.get(i++));
            } else {
                result.add(right.get(j++));
            }
        }
        while (i < left.size()) {
            result.add(left.get(i++));
        }
        while (j < right.size()) {
            result.add(right.get(j++));
        }
        return result;
    }

    public static <T> List<T> mergeSort(
            List<T> values, Comparator<? super T> comparator) {
        validate(values, comparator);
        if (values.size() < 2) {
            return new ArrayList<>(values);
        }

        values = indexed(values);
        int midpoint = values.size() / 2;
        List<T> left = mergeSort(values.subList(0, midpoint), comparator);
        List<T> right = mergeSort(values.subList(midpoint, values.size()), comparator);
        return mergeSorted(left, right, comparator);
    }

    public static <T> List<T> bottomUpMergeSort(
            List<T> values, Comparator<? super T> comparator) {
        validate(values, comparator);
        List<T> current = new ArrayList<>(values);
        int n = current.size();
        for (int width = 1; width < n; width = width > n / 2 ? n : width * 2) {
            List<T> next = new ArrayList<>(n);
            for (int start = 0; start < n;) {
                int mid = start + Math.min(width, n - start);
                int end = mid + Math.min(width, n - mid);
                next.addAll(mergeSorted(current.subList(start, mid),
                        current.subList(mid, end), comparator));
                start = end;
            }
            current = next;
        }
        return current;
    }

    private static <T> List<T> indexed(List<T> values) {
        return values instanceof RandomAccess ? values : new ArrayList<>(values);
    }

    private static <T> void validate(List<T> values, Comparator<? super T> comparator) {
        if (values == null || comparator == null) {
            throw new IllegalArgumentException("list and comparator must not be null");
        }
        for (T value : values) {
            if (value == null) {
                throw new IllegalArgumentException("list element must not be null");
            }
        }
    }
}
