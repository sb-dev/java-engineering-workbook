package training.day02.solution;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class QueueWarmupReferenceCheck {
    @Test
    void keepsFifoOrder() {
        assertThat(QueueWarmup.drainInOrder(new String[]{"a", "b", "c"}))
                .containsExactly("a", "b", "c");
    }

    @Test
    void returnsEmptyListForEmptyArray() {
        assertThat(QueueWarmup.drainInOrder(new String[0])).isEmpty();
    }

    @Test
    void handlesOneItem() {
        assertThat(QueueWarmup.drainInOrder(new String[]{"only"})).containsExactly("only");
    }

    @Test
    void preservesDuplicatesAndBlanks() {
        assertThat(QueueWarmup.drainInOrder(new String[]{"", "x", "x", " "}))
                .containsExactly("", "x", "x", " ");
    }

    @Test
    void rejectsNullArray() {
        assertThatThrownBy(() -> QueueWarmup.drainInOrder(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void rejectsNullElementAtAnyPosition() {
        assertThatThrownBy(() -> QueueWarmup.drainInOrder(new String[]{null, "x"}))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> QueueWarmup.drainInOrder(new String[]{"x", null}))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void doesNotChangeOriginalArray() {
        String[] input = {"a", "b"};
        QueueWarmup.drainInOrder(input);
        assertThat(input).containsExactly("a", "b");
    }
}
