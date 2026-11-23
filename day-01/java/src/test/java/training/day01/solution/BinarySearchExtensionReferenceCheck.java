package training.day01.solution;

import java.util.Arrays;
import java.util.Random;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BinarySearchExtensionReferenceCheck {
    @Test
    void returnsMinusOneForEmptyInput() {
        assertThat(BinarySearch.firstIndexOf(new int[]{}, 4)).isEqualTo(-1);
    }

    @Test
    void handlesSingleElementInput() {
        assertThat(BinarySearch.firstIndexOf(new int[]{4}, 4)).isZero();
        assertThat(BinarySearch.firstIndexOf(new int[]{4}, 3)).isEqualTo(-1);
    }

    @ParameterizedTest
    @CsvSource({"1, 0", "4, 2", "9, 5"})
    void returnsTheFirstIndexOfEachRepeatedValue(int target, int expectedIndex) {
        assertThat(BinarySearch.firstIndexOf(new int[]{1, 1, 4, 4, 4, 9, 9}, target))
                .isEqualTo(expectedIndex);
    }

    @Test
    void returnsZeroWhenAllValuesMatch() {
        assertThat(BinarySearch.firstIndexOf(new int[]{4, 4, 4, 4}, 4)).isZero();
    }

    @ParameterizedTest
    @CsvSource({"-4, 0", "0, 1", "7, 2", "12, 3"})
    void handlesUniqueValuesInAnEvenLengthArray(int target, int expectedIndex) {
        assertThat(BinarySearch.firstIndexOf(new int[]{-4, 0, 7, 12}, target))
                .isEqualTo(expectedIndex);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 2, 5, 10})
    void returnsMinusOneForAbsentValues(int target) {
        assertThat(BinarySearch.firstIndexOf(new int[]{1, 1, 4, 4, 9, 9}, target))
                .isEqualTo(-1);
    }

    @Test
    void handlesRepeatedIntegerLimits() {
        int[] values = {Integer.MIN_VALUE, Integer.MIN_VALUE, 0,
                Integer.MAX_VALUE, Integer.MAX_VALUE};

        assertThat(BinarySearch.firstIndexOf(values, Integer.MIN_VALUE)).isZero();
        assertThat(BinarySearch.firstIndexOf(values, Integer.MAX_VALUE)).isEqualTo(3);
        assertThat(BinarySearch.firstIndexOf(values, 1)).isEqualTo(-1);
    }

    @Test
    void doesNotChangeTheInput() {
        int[] values = {-9, 0, 4, 4, 12};
        int[] before = values.clone();

        BinarySearch.firstIndexOf(values, 4);
        BinarySearch.firstIndexOf(values, 5);

        assertThat(values).containsExactly(before);
    }

    @Test
    void rejectsNull() {
        assertThatThrownBy(() -> BinarySearch.firstIndexOf(null, 4))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void agreesWithALinearOracleOnDeterministicGeneratedCases() {
        Random random = new Random(20261112L);
        for (int sample = 0; sample < 200; sample++) {
            int[] values = new int[random.nextInt(129)];
            for (int index = 0; index < values.length; index++) {
                values[index] = random.nextInt(201) - 100;
            }
            Arrays.sort(values);
            int[] before = values.clone();

            for (int query = 0; query < 30; query++) {
                int target = random.nextInt(241) - 120;
                assertThat(BinarySearch.firstIndexOf(values, target))
                        .as("sample %s, target %s", sample, target)
                        .isEqualTo(linearFirstIndex(values, target));
            }

            assertThat(values).containsExactly(before);
        }
    }

    private static int linearFirstIndex(int[] values, int target) {
        for (int index = 0; index < values.length; index++) {
            if (values[index] == target) {
                return index;
            }
        }
        return -1;
    }
}
