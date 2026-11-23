package training.day06.exercise;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class EnvironmentTest {
    @Test
    void java21AndStarterCompile() {
        assertThat(Runtime.version().feature()).isGreaterThanOrEqualTo(21);
        assertThat(new BinarySearchTree()).isNotNull();
        assertThat(new TimelineIndex()).isNotNull();
    }
}
