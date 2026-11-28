package training.day08.exercise;

import org.junit.jupiter.api.Test;
import static org.assertj.core.api.Assertions.assertThat;

class EnvironmentTest {
    @Test void java21AndTestLibrariesAreAvailable() {
        assertThat(Runtime.version().feature()).isGreaterThanOrEqualTo(21);
        assertThat(java.util.List.of("ready").getFirst()).isEqualTo("ready");
    }
}
