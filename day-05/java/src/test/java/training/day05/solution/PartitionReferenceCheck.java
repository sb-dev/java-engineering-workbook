package training.day05.solution;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class PartitionReferenceCheck {
    @Test
    void handlesAWorkedExampleAndBoundaries() {
        int[] values = {4, 2, 7, 4, 1};
        assertThat(Partition.partition(values, 0, 4)).isEqualTo(2);
        assertThat(values).containsExactly(1, 2, 4, 4, 7);

        int[] one = {42};
        assertThat(Partition.partition(one, 0, 0)).isEqualTo(0);
        assertThat(one).containsExactly(42);
    }

    @Test
    void rejectsNullAndInvalidRanges() {
        int[] values = {1, 2, 3};
        assertThatThrownBy(() -> Partition.partition(null, 0, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Partition.partition(new int[0], 0, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Partition.partition(values, -1, 2))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Partition.partition(values, 1, 3))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> Partition.partition(values, 2, 1))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void preservesMultisetsAndRangesOnDeterministicCases() {
        Random random = new Random(5012);
        for (int iteration = 0; iteration < 4_000; iteration++) {
            int length = 1 + random.nextInt(50);
            int[] values = random.ints(length, -8, 9).toArray();
            int[] before = values.clone();
            int low = random.nextInt(length);
            int high = low + random.nextInt(length - low);
            int pivot = before[low];

            int pivotIndex = Partition.partition(values, low, high);
            assertThat(pivotIndex).isBetween(low, high);
            assertThat(values[pivotIndex]).isEqualTo(pivot);
            for (int i = low; i < pivotIndex; i++) {
                assertThat(values[i]).isLessThan(pivot);
            }
            for (int i = pivotIndex + 1; i <= high; i++) {
                assertThat(values[i]).isGreaterThanOrEqualTo(pivot);
            }
            for (int i = 0; i < low; i++) {
                assertThat(values[i]).isEqualTo(before[i]);
            }
            for (int i = high + 1; i < length; i++) {
                assertThat(values[i]).isEqualTo(before[i]);
            }
            int[] sortedBefore = Arrays.copyOfRange(before, low, high + 1);
            int[] sortedAfter = Arrays.copyOfRange(values, low, high + 1);
            Arrays.sort(sortedBefore);
            Arrays.sort(sortedAfter);
            assertThat(sortedAfter).containsExactly(sortedBefore);
        }
    }
}
