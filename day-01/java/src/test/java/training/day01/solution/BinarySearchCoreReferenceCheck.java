package training.day01.solution;

import java.util.Arrays;
import java.util.Random;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BinarySearchCoreReferenceCheck {
    @Test
    void returnsMinusOneForEmptyInput() {
        assertThat(BinarySearch.findAny(new int[]{}, 4)).isEqualTo(-1);
    }

    @Test
    void findsTheOnlyElement() {
        assertThat(BinarySearch.findAny(new int[]{4}, 4)).isZero();
    }

    @ParameterizedTest
    @ValueSource(ints = {3, 5})
    void handlesMissingTargetsInSingleElementInput(int target) {
        assertThat(BinarySearch.findAny(new int[]{4}, target)).isEqualTo(-1);
    }

    @ParameterizedTest
    @CsvSource({"-9, 0", "-4, 1", "0, 2", "3, 3", "7, 4", "12, 5", "20, 6"})
    void findsEachPositionInAnOddLengthArray(int target, int expectedIndex) {
        assertThat(BinarySearch.findAny(new int[]{-9, -4, 0, 3, 7, 12, 20}, target))
                .isEqualTo(expectedIndex);
    }

    @ParameterizedTest
    @CsvSource({"-4, 0", "0, 1", "7, 2", "12, 3"})
    void findsEachPositionInAnEvenLengthArray(int target, int expectedIndex) {
        assertThat(BinarySearch.findAny(new int[]{-4, 0, 7, 12}, target))
                .isEqualTo(expectedIndex);
    }

    @ParameterizedTest
    @ValueSource(ints = {-10, -8, 2, 8, 21})
    void returnsMinusOneForTargetsBelowBetweenAndAboveTheValues(int target) {
        assertThat(BinarySearch.findAny(new int[]{-9, -4, 0, 3, 7, 12, 20}, target))
                .isEqualTo(-1);
    }

    @Test
    void acceptsAnyMatchingIndexWhenDuplicatesExist() {
        int[] values = {1, 4, 4, 4, 9};
        int index = BinarySearch.findAny(values, 4);

        assertThat(index).isBetween(1, 3);
        assertThat(values[index]).isEqualTo(4);
    }

    @Test
    void handlesAnArrayOfEqualValues() {
        int[] values = {4, 4, 4, 4};
        int index = BinarySearch.findAny(values, 4);

        assertThat(index).isBetween(0, values.length - 1);
        assertThat(values[index]).isEqualTo(4);
        assertThat(BinarySearch.findAny(values, 5)).isEqualTo(-1);
    }

    @Test
    void handlesIntegerLimits() {
        int[] values = {Integer.MIN_VALUE, -1, 0, Integer.MAX_VALUE};

        assertThat(BinarySearch.findAny(values, Integer.MIN_VALUE)).isZero();
        assertThat(BinarySearch.findAny(values, Integer.MAX_VALUE)).isEqualTo(3);
        assertThat(BinarySearch.findAny(values, 1)).isEqualTo(-1);
    }

    @Test
    void doesNotChangeTheInput() {
        int[] values = {-9, 0, 4, 4, 12};
        int[] before = values.clone();

        BinarySearch.findAny(values, 4);
        BinarySearch.findAny(values, 5);

        assertThat(values).containsExactly(before);
    }

    @Test
    void rejectsNull() {
        assertThatThrownBy(() -> BinarySearch.findAny(null, 4))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void agreesWithALinearOracleOnDeterministicGeneratedCases() {
        Random random = new Random(20261111L);
        for (int sample = 0; sample < 200; sample++) {
            int[] values = new int[random.nextInt(129)];
            for (int index = 0; index < values.length; index++) {
                values[index] = random.nextInt(201) - 100;
            }
            Arrays.sort(values);
            int[] before = values.clone();

            for (int query = 0; query < 30; query++) {
                int target = random.nextInt(241) - 120;
                int actual = BinarySearch.findAny(values, target);
                int expected = linearFirstIndex(values, target);
                if (expected == -1) {
                    assertThat(actual).as("sample %s, target %s", sample, target).isEqualTo(-1);
                } else {
                    assertThat(actual).as("sample %s, target %s", sample, target)
                            .isBetween(0, values.length - 1);
                    assertThat(values[actual]).isEqualTo(target);
                }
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
