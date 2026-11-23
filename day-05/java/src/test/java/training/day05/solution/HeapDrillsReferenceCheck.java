package training.day05.solution;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class HeapDrillsReferenceCheck {
    @Test
    void retainsDuplicatesAndUsesPriorityOrder() {
        int[] input = {Integer.MAX_VALUE, 0, Integer.MIN_VALUE, 0};
        assertThat(HeapDrills.ascending(input))
                .containsExactly(Integer.MIN_VALUE, 0, 0, Integer.MAX_VALUE);
        assertThat(HeapDrills.descending(input))
                .containsExactly(Integer.MAX_VALUE, 0, 0, Integer.MIN_VALUE);
        assertThat(input).containsExactly(Integer.MAX_VALUE, 0, Integer.MIN_VALUE, 0);
    }

    @Test
    void handlesEmptyValuesAndRejectsNull() {
        assertThat(HeapDrills.ascending(new int[0])).isEmpty();
        assertThat(HeapDrills.descending(new int[0])).isEmpty();
        assertThatThrownBy(() -> HeapDrills.ascending(null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> HeapDrills.descending(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void swapsAndValidatesBounds() {
        int[] values = {1, 2, 3};
        HeapDrills.swap(values, 0, 2);
        HeapDrills.swap(values, 1, 1);
        assertThat(values).containsExactly(3, 2, 1);
        assertThatThrownBy(() -> HeapDrills.swap(null, 0, 0))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> HeapDrills.swap(values, -1, 1))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> HeapDrills.swap(values, 1, 3))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
