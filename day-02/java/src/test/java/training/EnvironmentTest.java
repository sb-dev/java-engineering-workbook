package training;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EnvironmentTest {
    @Test
    void runsJunitAndAssertJ() {
        // Confirms the test setup; it does not test the exercises.
        assertThat("Day 02 Java").startsWith("Day 02");
    }
}
