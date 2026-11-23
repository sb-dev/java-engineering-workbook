package training.day02.solution;

import java.util.ArrayDeque;
import java.util.Deque;

public final class DelimiterValidator {
    private DelimiterValidator() {
    }

    public static boolean isBalanced(String input) {
        return firstErrorIndex(input) == -1;
    }

    public static int firstErrorIndex(String input) {
        if (input == null) {
            throw new IllegalArgumentException("input must not be null");
        }

        Deque<Character> open = new ArrayDeque<>();
        for (int i = 0; i < input.length(); i++) {
            char current = input.charAt(i);
            if (current == '(' || current == '[' || current == '{') {
                open.push(current);
            } else if (current == ')' || current == ']' || current == '}') {
                if (open.isEmpty() || open.pop() != expectedOpening(current)) {
                    return i;
                }
            }
        }
        return open.isEmpty() ? -1 : input.length();
    }

    private static char expectedOpening(char closing) {
        return switch (closing) {
            case ')' -> '(';
            case ']' -> '[';
            case '}' -> '{';
            default -> throw new IllegalArgumentException("not a closing delimiter");
        };
    }
}
