package training.day03.solution;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FrequencyCounterReferenceCheck {
    @Test
    void countsRepeatedValuesWithoutDependingOnMapOrder() {
        assertThat(FrequencyCounter.count(List.of("a", "b", "a", "", "")))
                .containsExactlyInAnyOrderEntriesOf(Map.of("a", 2, "b", 1, "", 2));
    }

    @Test
    void emptyInputReturnsEmptyMap() {
        assertThat(FrequencyCounter.count(List.of())).isEmpty();
    }

    @Test
    void nullInputOrElementIsRejected() {
        assertThatThrownBy(() -> FrequencyCounter.count(null)).isInstanceOf(IllegalArgumentException.class);
        List<String> values = new ArrayList<>();
        values.add(null);
        assertThatThrownBy(() -> FrequencyCounter.count(values)).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void inputOrderAndElementsAreUnchanged() {
        List<String> input = new ArrayList<>(List.of("a", "b", "a"));
        FrequencyCounter.count(input);
        assertThat(input).containsExactly("a", "b", "a");
    }
}
