package training.day04.exercise;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EnvironmentTest {
    @Test
    void java21AndFixturesAreAvailable() {
        assertThat(Runtime.version().feature()).isGreaterThanOrEqualTo(21);
        assertThat(new Event("A", 2).priority()).isEqualTo(2);
    }
}
