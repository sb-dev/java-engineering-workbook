package training.day05.exercise;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class HeapDrillsTest {
    @Test
    void drainsInBothDirections() {
        int[] input = {5, 2, 5, -1};
        assertThat(HeapDrills.ascending(input)).containsExactly(-1, 2, 5, 5);
        assertThat(HeapDrills.descending(input)).containsExactly(5, 5, 2, -1);
        assertThat(input).containsExactly(5, 2, 5, -1);
    }

    @Test
    void swapsTwoPositions() {
        int[] input = {10, 20, 30};
        HeapDrills.swap(input, 0, 2);
        assertThat(input).containsExactly(30, 20, 10);
    }

    // TODO: Add tests for empty input, null input and invalid swap indices.
}
