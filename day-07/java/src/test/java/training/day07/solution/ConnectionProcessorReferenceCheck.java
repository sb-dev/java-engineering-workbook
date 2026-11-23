package training.day07.solution;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import java.util.ArrayList;
import java.util.List;
import java.util.OptionalInt;
import org.junit.jupiter.api.Test;
import training.day07.common.Connection;

class ConnectionProcessorReferenceCheck {
    @Test
    void countsComponentsAfterEveryConnection() {
        List<Connection> events = List.of(
                new Connection(0, 1), new Connection(2, 3),
                new Connection(1, 2), new Connection(4, 4), new Connection(3, 5));
        assertThat(ConnectionProcessor.componentCounts(6, events))
                .containsExactly(5, 4, 3, 3, 2);
        assertThat(events).hasSize(5);
    }

    @Test
    void handlesEmptyInputAndIndependentResultList() {
        assertThat(ConnectionProcessor.componentCounts(0, List.of())).isEmpty();
        assertThat(ConnectionProcessor.componentCounts(1, List.of(new Connection(0, 0))))
                .containsExactly(1);
        List<Connection> input = new ArrayList<>(List.of(new Connection(0, 1)));
        List<Integer> output = ConnectionProcessor.componentCounts(2, input);
        output.set(0, 99);
        assertThat(ConnectionProcessor.componentCounts(2, input)).containsExactly(1);
        assertThat(input).hasSize(1);
    }

    @Test
    void validatesListsAndNodeIndices() {
        assertThatThrownBy(() -> ConnectionProcessor.componentCounts(2, null))
                .isInstanceOf(IllegalArgumentException.class);
        List<Connection> nullable = new ArrayList<>();
        nullable.add(null);
        assertThatThrownBy(() -> ConnectionProcessor.componentCounts(2, nullable))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ConnectionProcessor.componentCounts(-1, List.of()))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> ConnectionProcessor.componentCounts(2, List.of(new Connection(0, 2))))
                .isInstanceOf(IndexOutOfBoundsException.class);
    }

    @Test
    void optionalExtensionFindsFirstCompletionEvent() {
        List<Connection> events = List.of(new Connection(0, 1), new Connection(1, 2),
                new Connection(0, 2));
        assertThat(ConnectionProcessor.firstFullyConnected(3, events)).isEqualTo(OptionalInt.of(1));
        assertThat(ConnectionProcessor.firstFullyConnected(3, List.of(new Connection(0, 1))))
                .isEqualTo(OptionalInt.empty());
        assertThat(ConnectionProcessor.firstFullyConnected(1, List.of())).isEmpty();
        assertThat(ConnectionProcessor.firstFullyConnected(0, List.of())).isEmpty();
    }
}
