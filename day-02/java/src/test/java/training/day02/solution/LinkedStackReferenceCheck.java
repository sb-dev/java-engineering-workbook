package training.day02.solution;

import org.junit.jupiter.api.Test;

import java.util.NoSuchElementException;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class LinkedStackReferenceCheck {
    @Test
    void newStackIsEmpty() {
        LinkedStack<String> stack = new LinkedStack<>();
        assertThat(stack.isEmpty()).isTrue();
        assertThat(stack.size()).isZero();
    }

    @Test
    void popsInReversePushOrder() {
        LinkedStack<String> stack = new LinkedStack<>();
        stack.push("a");
        stack.push("b");
        stack.push("c");
        assertThat(stack.pop()).isEqualTo("c");
        assertThat(stack.pop()).isEqualTo("b");
        assertThat(stack.pop()).isEqualTo("a");
        assertThat(stack.isEmpty()).isTrue();
    }

    @Test
    void peekDoesNotChangeStack() {
        LinkedStack<String> stack = new LinkedStack<>();
        stack.push("a");
        stack.push("b");
        assertThat(stack.peek()).isEqualTo("b");
        assertThat(stack.peek()).isEqualTo("b");
        assertThat(stack.size()).isEqualTo(2);
        assertThat(stack.pop()).isEqualTo("b");
    }

    @Test
    void sizeTracksPushAndPop() {
        LinkedStack<Integer> stack = new LinkedStack<>();
        stack.push(1);
        stack.push(2);
        assertThat(stack.size()).isEqualTo(2);
        stack.pop();
        assertThat(stack.size()).isEqualTo(1);
        stack.pop();
        assertThat(stack.size()).isZero();
    }

    @Test
    void pushRejectsNullAndPreservesState() {
        LinkedStack<String> stack = new LinkedStack<>();
        stack.push("kept");
        assertThatThrownBy(() -> stack.push(null))
                .isInstanceOf(IllegalArgumentException.class);
        assertThat(stack.size()).isEqualTo(1);
        assertThat(stack.peek()).isEqualTo("kept");
    }

    @Test
    void popOnEmptyThrows() {
        assertThatThrownBy(() -> new LinkedStack<String>().pop())
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void peekOnEmptyThrows() {
        assertThatThrownBy(() -> new LinkedStack<String>().peek())
                .isInstanceOf(NoSuchElementException.class);
    }

    @Test
    void canReuseAfterBecomingEmpty() {
        LinkedStack<Integer> stack = new LinkedStack<>();
        stack.push(3);
        assertThat(stack.pop()).isEqualTo(3);
        stack.push(4);
        assertThat(stack.pop()).isEqualTo(4);
    }

    @Test
    void separateInstancesDoNotShareNodes() {
        LinkedStack<String> first = new LinkedStack<>();
        LinkedStack<String> second = new LinkedStack<>();
        first.push("first");
        second.push("second");
        assertThat(first.pop()).isEqualTo("first");
        assertThat(second.pop()).isEqualTo("second");
    }

    @Test
    void handlesLongSequenceWithoutRecursion() {
        LinkedStack<Integer> stack = new LinkedStack<>();
        for (int i = 0; i < 10_000; i++) {
            stack.push(i);
        }
        for (int i = 9_999; i >= 0; i--) {
            assertThat(stack.pop()).isEqualTo(i);
        }
        assertThat(stack.isEmpty()).isTrue();
    }
}
