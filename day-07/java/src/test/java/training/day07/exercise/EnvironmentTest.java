package training.day07.exercise;

import static org.assertj.core.api.Assertions.assertThat;
import org.junit.jupiter.api.Test;

class EnvironmentTest {
    @Test
    void java21AndAssertJAreAvailable() {
        assertThat(Runtime.version().feature()).isGreaterThanOrEqualTo(21);
        assertThat("java".toUpperCase()).isEqualTo("JAVA");
    }
}
