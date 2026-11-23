package training.day01.spring;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class GreetingServiceVerificationTest {
    private final GreetingService service = new GreetingService(new GreetingFormatter());

    @Test
    void formatsAName() {
        assertThat(service.greet("Samir")).isEqualTo("Hello, Samir");
    }

    @Test
    void preservesNonblankInput() {
        assertThat(service.greet(" Samir ")).isEqualTo("Hello,  Samir ");
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {" ", "\t", "\n", " \t\n "})
    void rejectsMissingOrBlankNames(String name) {
        assertThatThrownBy(() -> service.greet(name))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
