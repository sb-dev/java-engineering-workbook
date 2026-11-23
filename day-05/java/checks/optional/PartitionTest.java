package training.day05.exercise;

import org.junit.jupiter.api.Test;

import java.util.Arrays;

import static org.assertj.core.api.Assertions.assertThat;

class PartitionTest {
    @Test
    void putsPivotBetweenSmallerAndLargerValues() {
        int[] input = {4, 2, 7, 4, 1};
        int pivotIndex = Partition.partition(input, 0, input.length - 1);
        assertThat(pivotIndex).isEqualTo(2);
        assertThat(input[pivotIndex]).isEqualTo(4);
        for (int i = 0; i < pivotIndex; i++) {
            assertThat(input[i]).isLessThan(4);
        }
        for (int i = pivotIndex + 1; i < input.length; i++) {
            assertThat(input[i]).isGreaterThanOrEqualTo(4);
        }
        Arrays.sort(input);
        assertThat(input).containsExactly(1, 2, 4, 4, 7);
    }

    // TODO: Add tests for duplicates, sorted values and an inner subrange.
}
