package training.day03.exercise;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EnvironmentTest {
    @Test
    void java21AndAssertionsAreAvailable() {
        assertThat(Runtime.version().feature()).isGreaterThanOrEqualTo(21);
        assertThat("account".toUpperCase()).isEqualTo("ACCOUNT");
    }
}
