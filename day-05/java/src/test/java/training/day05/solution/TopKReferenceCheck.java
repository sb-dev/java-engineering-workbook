package training.day05.solution;

import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TopKReferenceCheck {
    @Test
    void handlesDuplicatesAndExtremeValues() {
        assertThat(TopK.largestK(new int[]{7, 2, 9, 4, 9, 1}, 3))
                .containsExactly(9, 9, 7);
        assertThat(TopK.largestK(new int[]{Integer.MIN_VALUE, 0, Integer.MAX_VALUE}, 2))
                .containsExactly(Integer.MAX_VALUE, 0);
    }

    @Test
    void handlesKBoundariesAndRejectsInvalidInput() {
        assertThat(TopK.largestK(new int[0], 0)).isEmpty();
        assertThat(TopK.largestK(new int[]{3, 1, 2}, 0)).isEmpty();
        assertThat(TopK.largestK(new int[]{3, 1, 2}, 3)).containsExactly(3, 2, 1);
        assertThatThrownBy(() -> TopK.largestK(null, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> TopK.largestK(new int[]{1}, -1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> TopK.largestK(new int[]{1}, 2))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void matchesSortingOnDeterministicGeneratedCases() {
        Random random = new Random(15005);
        for (int iteration = 0; iteration < 6_000; iteration++) {
            int length = random.nextInt(75);
            int[] input = random.ints(length, -15, 16).toArray();
            int[] before = input.clone();
            int k = random.nextInt(length + 1);
            List<Integer> expected = Arrays.stream(input).boxed()
                    .sorted(Comparator.reverseOrder()).limit(k).toList();
            assertThat(TopK.largestK(input, k)).containsExactlyElementsOf(expected);
            assertThat(input).containsExactly(before);
        }
    }
}
