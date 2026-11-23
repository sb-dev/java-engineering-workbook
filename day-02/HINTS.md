# Day 2 — Progressive hints

Open one level at a time. Type your own answer before looking at the next level. Record the highest level used in `REVIEW.md`.

## 1. Generic linked stack

### Level 1

The head reference is the stack top. Keep a separate size counter. A nested node stores its value and the previous top.

### Level 2

On push, construct a node whose `next` is the old top, then replace the top. On pop, capture the old top's value, move top to `top.next`, and decrease size. Check empty before reading `top.value`.

### Level 3 — syntax

```java
private static final class Node<T> {
    private final T value;
    private final Node<T> next;

    private Node(T value, Node<T> next) {
        this.value = value;
        this.next = next;
    }
}
```

The outer class uses `private Node<T> top;`. A static nested node needs its own `<T>` declaration. `NoSuchElementException` is in `java.util`.

## 2. Queue warmup

### Level 1

Use a deque as a FIFO queue. Put new items at one end and take them from the other.

### Level 2

`ArrayDeque.addLast` adds at the tail; `removeFirst` takes the head. Create a separate result list. Reject null before passing items to `ArrayDeque`.

### Level 3 — API reminder

```java
Deque<String> queue = new ArrayDeque<>();
queue.addLast("first");
String next = queue.removeFirst();
```

Return the collected values, not the deque. `ArrayDeque` rejects null elements.

## 3. Delimiter validator

### Level 1 — model the open delimiters

Push each opening delimiter. When a closing delimiter arrives, it must match the most recent unmatched opening delimiter.

### Level 2 — branch by character

For `(`, `[` or `{`, push the character. For `)`, `]` or `}`, fail if the stack is empty. Otherwise pop and compare the pair. Ignore every other character. At the end, an empty stack means balanced input.

### Level 3 — matching and tests

Use `Deque<Character> open = new ArrayDeque<>();`. For the closing bracket, a `switch` can tell you the required opening character. Compare the popped `char` with that required character. A useful trace is `([)]`: the closing `)` expects `(` but the top is `[`. Test `""`, `"abc"`, `"("`, `")"`, `"()[]{}"`, and a nested example.

## 4. Optional first error index

### Level 1

The boolean method cannot tell you where the error occurred. Walk the input with an index and return immediately on the first bad closer.

### Level 2

After the loop, if opening brackets remain, return the input length. If none remain, return `-1`. You can share a small private `matches` helper with the boolean method, but do not introduce a general parser.

## 5. Spring and Mockito

### Level 1 — constructor and bean

Keep one final `MessageSender` field. A `@Configuration` class can provide a `@Bean` method that accepts `MessageSender` and returns `new NotificationService(sender)`.

### Level 2 — direct unit test

Mock `MessageSender`, stub one `send(recipient, message)` call, create the service with the mock, call `notify`, assert the return value and verify the exact interaction. A direct test does not start Spring.

### Level 3 — syntax reminder

```java
MessageSender sender = Mockito.mock(MessageSender.class);
Mockito.when(sender.send("r", "hello")).thenReturn("accepted");
// Construct and invoke your service here.
Mockito.verify(sender).send("r", "hello");
```

For invalid input, verify no interactions with `Mockito.verifyNoInteractions(sender)`. A separate context test checks `@Bean` wiring; it does not replace a direct unit test.
