package training.day02.solution;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DelimiterValidatorCoreReferenceCheck {
    @ParameterizedTest
    @ValueSource(strings = {"", "plain text", "()", "[]", "{}", "()[]{}", "([{}])", "a(b[c]{d})", "(((x)))", "[(one)]{two}", "{[()]}", "\\(\\)"})
    void acceptsBalancedText(String input) {
        // Backslashes have no special meaning: the final case contains balanced parentheses.
        assertThat(DelimiterValidator.isBalanced(input)).isTrue();
    }

    @ParameterizedTest
    @ValueSource(strings = {")", "(", "]", "[", "}", "{", "([)]", "([]", "(()))", "}{", "a(b]", "([{}]))", "[(])", "((]", "a]b["})
    void rejectsUnbalancedText(String input) {
        assertThat(DelimiterValidator.isBalanced(input)).isFalse();
    }

    @Test
    void rejectsNull() {
        assertThatThrownBy(() -> DelimiterValidator.isBalanced(null))
                .isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void doesNotTreatQuotesAsSpecial() {
        assertThat(DelimiterValidator.isBalanced("'(' ")).isFalse();
        assertThat(DelimiterValidator.isBalanced("\"[\" ")).isFalse();
    }

    @Test
    void handlesDeepNesting() {
        String input = "(".repeat(10_000) + ")".repeat(10_000);
        assertThat(DelimiterValidator.isBalanced(input)).isTrue();
    }

    @Test
    void handlesLateMismatch() {
        String input = "(".repeat(5_000) + ")".repeat(4_999) + "]";
        assertThat(DelimiterValidator.isBalanced(input)).isFalse();
    }
}
