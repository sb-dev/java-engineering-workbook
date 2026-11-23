package training.day04.solution;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import training.day04.exercise.Event;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SortWarmupsReferenceCheck {
    @Test
    void ordersPriorityThenId() {
        assertThat(SortWarmups.sortByPriorityThenId(List.of(
                new Event("b", 2), new Event("x", 1), new Event("a", 2))))
                .containsExactly(new Event("x", 1), new Event("a", 2), new Event("b", 2));
    }

    @Test
    void handlesEmptyBlankIdsAndNegativePriority() {
        assertThat(SortWarmups.sortByPriorityThenId(List.of())).isEmpty();
        assertThat(SortWarmups.sortByPriorityThenId(List.of(
                new Event("", 0), new Event("z", -5), new Event("a", 0))))
                .containsExactly(new Event("z", -5), new Event("", 0), new Event("a", 0));
    }

    @Test
    void rejectsNullListEventAndId() {
        assertThatThrownBy(() -> SortWarmups.sortByPriorityThenId(null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> SortWarmups.sortByPriorityThenId(Arrays.asList(
                new Event("ok", 1), null))).isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> SortWarmups.sortByPriorityThenId(List.of(new Event(null, 1))))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void doesNotChangeInput() {
        List<Event> input = new ArrayList<>(List.of(new Event("b", 2), new Event("a", 1)));
        SortWarmups.sortByPriorityThenId(input);
        assertThat(input).containsExactly(new Event("b", 2), new Event("a", 1));
    }
}
