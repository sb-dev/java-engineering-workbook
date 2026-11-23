package training.day01.solution;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class JavaWarmupsReferenceCheck {
    @Test
    void countAtLeastIncludesValuesEqualToTheThreshold() {
        assertThat(JavaWarmups.countAtLeast(new int[]{4, 1, 4, 8}, 4)).isEqualTo(3);
    }

    @Test
    void countAtLeastReturnsZeroForEmptyInput() {
        assertThat(JavaWarmups.countAtLeast(new int[]{}, 4)).isZero();
    }

    @Test
    void countAtLeastHandlesNoMatches() {
        assertThat(JavaWarmups.countAtLeast(new int[]{1, 2, 3}, 4)).isZero();
    }

    @Test
    void countAtLeastHandlesNegativeValues() {
        assertThat(JavaWarmups.countAtLeast(new int[]{-8, -4, -1, 0}, -4)).isEqualTo(3);
    }

    @Test
    void countAtLeastHandlesIntegerLimits() {
        int[] values = {Integer.MIN_VALUE, 0, Integer.MAX_VALUE};
        assertThat(JavaWarmups.countAtLeast(values, Integer.MIN_VALUE)).isEqualTo(3);
        assertThat(JavaWarmups.countAtLeast(values, Integer.MAX_VALUE)).isEqualTo(1);
    }

    @Test
    void countAtLeastDoesNotChangeTheInput() {
        int[] values = {8, 1, 4};
        int[] before = values.clone();

        JavaWarmups.countAtLeast(values, 4);

        assertThat(values).containsExactly(before);
    }

    @Test
    void countAtLeastRejectsNull() {
        assertThatThrownBy(() -> JavaWarmups.countAtLeast(null, 0))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void joinWithCommaReturnsEmptyTextForEmptyInput() {
        assertThat(JavaWarmups.joinWithComma(new int[]{})).isEmpty();
    }

    @Test
    void joinWithCommaHandlesOneValueWithoutASeparator() {
        assertThat(JavaWarmups.joinWithComma(new int[]{7})).isEqualTo("7");
    }

    @Test
    void joinWithCommaKeepsOrderAndAddsNoSpacesOrTrailingSeparator() {
        assertThat(JavaWarmups.joinWithComma(new int[]{3, 1, 3})).isEqualTo("3,1,3");
    }

    @Test
    void joinWithCommaHandlesZeroAndNegativeValues() {
        assertThat(JavaWarmups.joinWithComma(new int[]{-5, 0, 8})).isEqualTo("-5,0,8");
    }

    @Test
    void joinWithCommaHandlesIntegerLimits() {
        assertThat(JavaWarmups.joinWithComma(new int[]{Integer.MIN_VALUE, Integer.MAX_VALUE}))
                .isEqualTo("-2147483648,2147483647");
    }

    @Test
    void joinWithCommaDoesNotChangeTheInput() {
        int[] values = {8, 1, 4};
        int[] before = values.clone();

        JavaWarmups.joinWithComma(values);

        assertThat(values).containsExactly(before);
    }

    @Test
    void joinWithCommaRejectsNull() {
        assertThatThrownBy(() -> JavaWarmups.joinWithComma(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @ParameterizedTest
    @ValueSource(ints = {0, 1, 42, Integer.MAX_VALUE})
    void requireNonNegativeReturnsTheAcceptedValue(int value) {
        assertThat(JavaWarmups.requireNonNegative(value)).isEqualTo(value);
    }

    @ParameterizedTest
    @ValueSource(ints = {-1, -42, Integer.MIN_VALUE})
    void requireNonNegativeRejectsNegativeValues(int value) {
        assertThatThrownBy(() -> JavaWarmups.requireNonNegative(value))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
