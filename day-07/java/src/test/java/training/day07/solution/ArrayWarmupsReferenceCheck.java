package training.day07.solution;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import org.junit.jupiter.api.Test;

class ArrayWarmupsReferenceCheck {
    @Test
    void createsIndependentIdentityArrays() {
        int[] first = ArrayWarmups.initializeParents(4);
        assertThat(first).containsExactly(0, 1, 2, 3);
        first[0] = 99;
        assertThat(ArrayWarmups.initializeParents(4)).containsExactly(0, 1, 2, 3);
        assertThat(ArrayWarmups.initializeParents(0)).isEmpty();
    }

    @Test
    void countsMatchesAndRejectsInvalidInputs() {
        int[] values = {4, -1, 4, 3, 4};
        assertThat(ArrayWarmups.countMatches(values, 4)).isEqualTo(3);
        assertThat(ArrayWarmups.countMatches(values, 7)).isZero();
        assertThat(ArrayWarmups.countMatches(new int[0], 4)).isZero();
        assertThat(values).containsExactly(4, -1, 4, 3, 4);
        assertThatThrownBy(() -> ArrayWarmups.initializeParents(-1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ArrayWarmups.countMatches(null, 4))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
