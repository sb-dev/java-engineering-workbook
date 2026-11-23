package training.day04.exercise;

import java.util.Comparator;
import java.util.List;

public final class StableMergeSort {
    private StableMergeSort() {
    }

    public static <T> List<T> mergeSorted(
            List<T> left, List<T> right, Comparator<? super T> comparator) {
        throw new UnsupportedOperationException("Implement the merge in exercise.md");
    }

    public static <T> List<T> mergeSort(
            List<T> values, Comparator<? super T> comparator) {
        throw new UnsupportedOperationException("Implement top-down mergesort in exercise.md");
    }

    public static <T> List<T> bottomUpMergeSort(
            List<T> values, Comparator<? super T> comparator) {
        throw new UnsupportedOperationException("Optional extension in exercise.md");
    }
}
