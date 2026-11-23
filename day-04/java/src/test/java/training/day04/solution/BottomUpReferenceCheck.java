package training.day04.solution;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import training.day04.exercise.Event;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BottomUpReferenceCheck {
    @Test
    void preservesStableOrderOnOddInput() {
        Event a = new Event("a", 2);
        Event b = new Event("b", 2);
        Event c = new Event("c", 2);
        Event low = new Event("low", 1);
        assertThat(StableMergeSort.bottomUpMergeSort(List.of(a, b, low, c),
                Comparator.comparingInt(Event::priority))).containsExactly(low, a, b, c);
    }

    @Test
    void handlesEmptyAndOddLengths() {
        assertThat(StableMergeSort.bottomUpMergeSort(List.<Integer>of(), Comparator.naturalOrder()))
                .isEmpty();
        assertThat(StableMergeSort.bottomUpMergeSort(List.of(3, 1, 2), Comparator.naturalOrder()))
                .containsExactly(1, 2, 3);
        assertThat(StableMergeSort.bottomUpMergeSort(List.of(5, 4, 3, 2, 1), Comparator.naturalOrder()))
                .containsExactly(1, 2, 3, 4, 5);
    }

    @Test
    void leavesInputUnmodifiedAndRejectsNull() {
        List<Integer> values = new ArrayList<>(List.of(2, 1));
        StableMergeSort.bottomUpMergeSort(values, Comparator.naturalOrder());
        assertThat(values).containsExactly(2, 1);
        assertThatThrownBy(() -> StableMergeSort.bottomUpMergeSort(null, Comparator.naturalOrder()))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void agreesWithTopDownForDeterministicInputs() {
        Random random = new Random(42L);
        for (int n = 0; n < 100; n++) {
            List<Integer> values = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                values.add(random.nextInt(21) - 10);
            }
            assertThat(StableMergeSort.bottomUpMergeSort(values, Comparator.naturalOrder()))
                    .containsExactlyElementsOf(StableMergeSort.mergeSort(values, Comparator.naturalOrder()));
        }
    }
}
