package training.day04.solution;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.List;
import java.util.Random;

import training.day04.exercise.Event;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class StableMergeSortReferenceCheck {
    private static final Comparator<Event> PRIORITY = Comparator.comparingInt(Event::priority);

    @Test
    void handlesSequentialListsWithoutIndexedTraversal() {
        class SequentialInput extends java.util.LinkedList<Integer> {
            SequentialInput(Integer... values) {
                super(List.of(values));
            }

            @Override
            public Integer get(int index) {
                throw new AssertionError("Use sequential traversal for linked inputs");
            }
        }
        assertThat(StableMergeSort.mergeSorted(new SequentialInput(1, 3),
                new SequentialInput(2, 4), Comparator.naturalOrder())).containsExactly(1, 2, 3, 4);
        assertThat(StableMergeSort.mergeSort(new SequentialInput(3, 1, 2),
                Comparator.naturalOrder())).containsExactly(1, 2, 3);
    }

    @Test
    void mergesAlreadySortedListsWithStableTies() {
        Event l1 = new Event("L1", 2);
        Event l2 = new Event("L2", 4);
        Event r1 = new Event("R1", 2);
        Event r2 = new Event("R2", 3);
        assertThat(StableMergeSort.mergeSorted(List.of(l1, l2), List.of(r1, r2), PRIORITY))
                .containsExactly(l1, r1, r2, l2);
    }

    @Test
    void mergeHandlesEmptySides() {
        assertThat(StableMergeSort.mergeSorted(List.<Integer>of(), List.<Integer>of(),
                Comparator.naturalOrder())).isEmpty();
        assertThat(StableMergeSort.mergeSorted(List.of(1, 3), List.<Integer>of(),
                Comparator.naturalOrder())).containsExactly(1, 3);
        assertThat(StableMergeSort.mergeSorted(List.<Integer>of(), List.of(0, 2),
                Comparator.naturalOrder())).containsExactly(0, 2);
    }

    @Test
    void mergeLeavesInputsUnchanged() {
        List<Integer> left = new ArrayList<>(List.of(-3, 2));
        List<Integer> right = new ArrayList<>(List.of(-1, 5));
        StableMergeSort.mergeSorted(left, right, Comparator.naturalOrder());
        assertThat(left).containsExactly(-3, 2);
        assertThat(right).containsExactly(-1, 5);
    }

    @Test
    void mergeSortPreservesEqualPriorityEncounterOrder() {
        Event first = new Event("A", 2);
        Event second = new Event("B", 2);
        Event third = new Event("C", 2);
        Event low = new Event("LOW", -1);
        assertThat(StableMergeSort.mergeSort(List.of(first, low, second, third), PRIORITY))
                .containsExactly(low, first, second, third);
    }

    @Test
    void sortsEmptySingleReverseAndDuplicateValues() {
        assertThat(StableMergeSort.mergeSort(List.<Integer>of(), Comparator.naturalOrder())).isEmpty();
        assertThat(StableMergeSort.mergeSort(List.of(5), Comparator.naturalOrder())).containsExactly(5);
        assertThat(StableMergeSort.mergeSort(List.of(5, 4, 3, 3, -1), Comparator.naturalOrder()))
                .containsExactly(-1, 3, 3, 4, 5);
    }

    @Test
    void followsReversedComparator() {
        assertThat(StableMergeSort.mergeSort(List.of(3, 1, 4, 1), Comparator.reverseOrder()))
                .containsExactly(4, 3, 1, 1);
    }

    @Test
    void rejectsNullInputsComparatorAndElements() {
        assertThatThrownBy(() -> StableMergeSort.mergeSort(null, Comparator.naturalOrder()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> StableMergeSort.mergeSort(List.of(1), null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> StableMergeSort.mergeSort(Arrays.asList(1, null),
                Comparator.naturalOrder())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> StableMergeSort.mergeSorted(null, List.of(1),
                Comparator.naturalOrder())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> StableMergeSort.mergeSorted(List.of(1), null,
                Comparator.naturalOrder())).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> StableMergeSort.mergeSorted(List.of(1), List.of(2), null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> StableMergeSort.mergeSorted(Arrays.asList(1, null), List.of(2),
                Comparator.naturalOrder())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void doesNotChangeInput() {
        List<Integer> values = new ArrayList<>(List.of(5, 4, 1, 2));
        StableMergeSort.mergeSort(values, Comparator.naturalOrder());
        assertThat(values).containsExactly(5, 4, 1, 2);
    }

    @Test
    void agreesWithJdkSortForDeterministicRandomInputs() {
        Random random = new Random(20261115L);
        for (int length = 0; length < 200; length++) {
            List<Integer> values = new ArrayList<>();
            for (int i = 0; i < length; i++) {
                values.add(random.nextInt(51) - 25);
            }
            List<Integer> expected = new ArrayList<>(values);
            expected.sort(Comparator.naturalOrder());
            assertThat(StableMergeSort.mergeSort(values, Comparator.naturalOrder()))
                    .containsExactlyElementsOf(expected);
        }
    }
}
