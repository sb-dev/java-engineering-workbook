package training.day03.solution;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DistinctValuesReferenceCheck {
    @Test
    void retainsFirstSeenOrder() {
        assertThat(DistinctValues.uniqueInFirstSeenOrder(List.of("red", "blue", "red", "green", "blue")))
                .containsExactly("red", "blue", "green");
    }

    @Test
    void permitsBlankValueAndEmptyList() {
        assertThat(DistinctValues.uniqueInFirstSeenOrder(List.of("", "", "x")))
                .containsExactly("", "x");
        assertThat(DistinctValues.uniqueInFirstSeenOrder(List.of())).isEmpty();
    }

    @Test
    void nullInputAndElementsAreRejected() {
        assertThatThrownBy(() -> DistinctValues.uniqueInFirstSeenOrder(null))
                .isInstanceOf(IllegalArgumentException.class);
        List<String> input = new ArrayList<>();
        input.add("first");
        input.add(null);
        assertThatThrownBy(() -> DistinctValues.uniqueInFirstSeenOrder(input))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void leavesSourceListUnchanged() {
        List<String> input = new ArrayList<>(List.of("x", "x", "y"));
        DistinctValues.uniqueInFirstSeenOrder(input);
        assertThat(input).containsExactly("x", "x", "y");
    }
}
