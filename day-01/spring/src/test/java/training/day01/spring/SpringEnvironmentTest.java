package training.day01.spring;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SpringEnvironmentTest {
    @Test
    void runsTheSuppliedFormatterAndTestLibraries() {
        // This verifies the supplied fixture, not the service you will write.
        assertThat(new GreetingFormatter().format("Samir")).isEqualTo("Hello, Samir");
    }
}
