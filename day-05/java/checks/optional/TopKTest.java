package training.day05.exercise;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class TopKTest {
    @Test
    void returnsLargestValuesAndKeepsDuplicates() {
        assertThat(TopK.largestK(new int[]{7, 2, 9, 4, 9, 1}, 3))
                .containsExactly(9, 9, 7);
    }

    // TODO: Add tests for k = 0, k = n, invalid k and extreme integers.
}
