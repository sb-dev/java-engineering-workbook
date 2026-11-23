package training;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class EnvironmentTest {
    @Test
    void runsJunitAndAssertJ() {
        // This checks the test setup. It does not test an exercise solution.
        assertThat("Java pairing").startsWith("Java").contains("pairing");
    }
}
