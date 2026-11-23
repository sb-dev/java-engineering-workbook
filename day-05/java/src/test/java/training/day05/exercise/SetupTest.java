package training.day05.exercise;

import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.PriorityQueue;

import static org.assertj.core.api.Assertions.assertThat;

class SetupTest {
    @Test
    void supportsJava21AndPriorityQueues() {
        assertThat(Runtime.version().feature()).isGreaterThanOrEqualTo(21);
        PriorityQueue<Integer> queue = new PriorityQueue<>(List.of(5, 1, 4));
        assertThat(queue.poll()).isEqualTo(1);
    }
}
