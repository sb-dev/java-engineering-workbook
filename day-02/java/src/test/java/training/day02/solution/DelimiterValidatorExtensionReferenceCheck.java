package training.day02.solution;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DelimiterValidatorExtensionReferenceCheck {
    static Stream<Arguments> cases() {
        return Stream.of(
                Arguments.of("", -1),
                Arguments.of("plain", -1),
                Arguments.of("a[b]", -1),
                Arguments.of("([{}])", -1),
                Arguments.of("(x]", 2),
                Arguments.of("([", 2),
                Arguments.of("([]", 3),
                Arguments.of("](", 0),
                Arguments.of("a(b]c)", 3),
                Arguments.of("()}", 2),
                Arguments.of("\\{", 2),
                Arguments.of("a{b[c]d", 7));
    }

    @ParameterizedTest
    @MethodSource("cases")
    void reportsFirstErrorIndex(String input, int expected) {
        assertThat(DelimiterValidator.firstErrorIndex(input)).isEqualTo(expected);
    }

    @Test
    void rejectsNull() {
        assertThatThrownBy(() -> DelimiterValidator.firstErrorIndex(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void treatsAllNonBracketsAsPlainText() {
        assertThat(DelimiterValidator.firstErrorIndex("'['")).isEqualTo(3);
    }
}
