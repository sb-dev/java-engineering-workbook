package training.day05.checks;

import training.day05.solution.HeapDrills;
import training.day05.solution.Partition;
import training.day05.solution.TopK;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

/** Dependency-free verification when Maven is unavailable. */
public final class ManualVerification {
    private ManualVerification() {
    }

    public static void main(String[] args) {
        int checks = 0;
        require(HeapDrills.ascending(new int[]{3, -1, 3}).equals(List.of(-1, 3, 3)));
        require(HeapDrills.descending(new int[]{3, -1, 3}).equals(List.of(3, 3, -1)));
        checks += 2;
        Random random = new Random(5505);
        for (int round = 0; round < 10_000; round++) {
            int n = random.nextInt(70);
            int[] input = random.ints(n, -20, 21).toArray();
            int k = random.nextInt(n + 1);
            int[] unchanged = input.clone();
            List<Integer> expected = Arrays.stream(input).boxed()
                    .sorted(Comparator.reverseOrder()).limit(k).toList();
            require(TopK.largestK(input, k).equals(expected));
            require(Arrays.equals(input, unchanged));
            checks += 2;
            if (n == 0) {
                continue;
            }
            int low = random.nextInt(n);
            int high = low + random.nextInt(n - low);
            int pivot = input[low];
            int[] before = input.clone();
            int p = Partition.partition(input, low, high);
            require(p >= low && p <= high && input[p] == pivot);
            for (int i = low; i < p; i++) require(input[i] < pivot);
            for (int i = p + 1; i <= high; i++) require(input[i] >= pivot);
            for (int i = 0; i < low; i++) require(input[i] == before[i]);
            for (int i = high + 1; i < n; i++) require(input[i] == before[i]);
            int[] sortedBefore = Arrays.copyOfRange(before, low, high + 1);
            int[] sortedAfter = Arrays.copyOfRange(input, low, high + 1);
            Arrays.sort(sortedBefore);
            Arrays.sort(sortedAfter);
            require(Arrays.equals(sortedBefore, sortedAfter));
            checks += 6;
        }
        expectIllegal(() -> TopK.largestK(null, 0));
        expectIllegal(() -> TopK.largestK(new int[]{1}, -1));
        expectIllegal(() -> TopK.largestK(new int[]{1}, 2));
        expectIllegal(() -> Partition.partition(new int[0], 0, 0));
        expectIllegal(() -> Partition.partition(new int[]{1}, 1, 0));
        checks += 5;
        System.out.println("PASS " + checks + " dependency-free Java checks (10,000 deterministic cases)");
    }

    private static void require(boolean condition) {
        if (!condition) throw new AssertionError("Verification failed");
    }

    private static void expectIllegal(Runnable action) {
        try {
            action.run();
        } catch (IllegalArgumentException expected) {
            return;
        }
        throw new AssertionError("Expected IllegalArgumentException");
    }
}
