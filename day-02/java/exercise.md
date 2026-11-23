# Day 2 Java exercises

Paths below start in the day folder unless the instructions name another directory.

## 1. Java typing

Create these classes in package `training.day02`. Put your tests under `java/src/test/java/training/day02/`; use names beginning with `My` so they do not clash with the optional checks.

### Drill A — Generic linked stack

Create `LinkedStack.java` with a generic public class `LinkedStack<T>`. Store the top item in a private linked node. Define a private static nested `Node<T>` class containing one value and a next-node reference.

Implement:

```java
public void push(T value)
public T pop()
public T peek()
public boolean isEmpty()
public int size()
```

- `push` makes the new item the top item. Reject `null` with `IllegalArgumentException`.
- `pop` removes and returns the top item. `peek` returns it without removal.
- On an empty stack, `pop` and `peek` throw `NoSuchElementException`.
- `isEmpty` and `size` reflect the current contents.
- Each operation must use O(1) time. Do not use `java.util.Stack` or a collection as the backing store.

Test a sequence of pushes and pops, a peek that does not remove an item, empty operations, and use with both `String` and `Integer`.

### Drill B — FIFO queue with `ArrayDeque`

Create `QueueWarmup.java`, a `public final` utility class with a private constructor. Implement:

```java
public static List<String> drainInOrder(String[] values)
```

Use `ArrayDeque<String>` as a queue. Add every input element at the tail, then remove elements from the head into a new `List<String>`.

- Return elements in their original order. Return an empty list for empty input.
- Reject a null array or any null element with `IllegalArgumentException`.
- Do not modify the input array. Use O(n) time and O(n) extra space.

Test `{"a", "b", "c"}`, an empty array, and null input. Keep this drill short; the interview challenge is the main coding task.

## 2. Princeton §1.3 — stacks, queues and generics

Read [the lesson](../LESSON.md). It contains the selected concepts needed here. You do not need the full Princeton programming assignment or the `algs4` dependency.

Explain aloud:

1. What does LIFO mean? How does it differ from FIFO?
2. Why are `push` and `pop` O(1) in a linked stack?
3. Why can resizing-array operations be O(1) *amortized* even if a resize costs O(n)?
4. What does `<T>` add to a stack implementation? What happens to primitive `int` values?
5. Why is `ArrayDeque` suitable for both stack and queue operations? When should you avoid a null item?

### Trace by hand

1. Stack: start empty; `push("A")`, `push("B")`, `pop()`, `push("C")`, `peek()`, `pop()`. Record returned values and remaining stack (top first).
2. Queue: start empty; `addLast("A")`, `addLast("B")`, `removeFirst()`, `addLast("C")`, `removeFirst()`. Record returned values and remaining queue (head first).
3. For `([{}])` and `([)]`, show the stack contents after each bracket. State the first position where the invalid example fails.

## 3. Coding challenge — validate nested delimiters

### Scenario

A configuration service accepts text that can contain nested `()`, `[]` and `{}`. Check whether every opening delimiter is closed in the correct order.

Create `java/src/main/java/training/day02/DelimiterValidator.java`. Use a `public final` utility class with a private constructor. Write your own `MyDelimiterValidatorTest.java`.

Implement:

```java
public static boolean isBalanced(String input)
```

### Contract

- Accept three delimiter pairs: `()`, `[]`, and `{}`.
- Ignore all other characters. Quotes and escape characters have **no special meaning** in this exercise.
- Return `true` for empty text or text with no delimiters.
- Return `false` if a closing delimiter has no opening match, closes the wrong type, or if an opening delimiter remains at the end.
- Throw `IllegalArgumentException` for null input.
- Do not transform the input. Scan it once with `ArrayDeque<Character>` as a stack.
- Target O(n) time and O(n) worst-case extra space, where n is the input length. Do not use regex, recursion, or repeated substring removal.

| Input | Expected |
| --- | --- |
| `"([{}])"` | `true` |
| `"a(b[c]{d})"` | `true` |
| `"([)]"` | `false` |
| `"([]"` | `false` |
| `"]"` | `false` |
| `"plain text"` | `true` |

### Pairing flow

1. State the contract and ask about characters outside the three pairs. Explain your stack choice.
2. Write a simple valid test, an incorrect nesting test, and an unmatched-closing test. Implement the core method.
3. Add empty input, mixed text, repeated pairs, missing openings, missing closings, and null tests.
4. Run tests, explain the stack invariant, and state why the scan is O(n). Stop at the block limit and record what remains.

**Invariant:** Before each new character, the stack contains opening delimiters not yet matched by a valid closing delimiter, with the most recent one on top. Use this to explain why a wrong closing delimiter must fail immediately.

If stuck, use one hint level at a time. Record the highest level in `REVIEW.md`.

### Optional extension — first error position

Only after the core validator works, add:

```java
public static int firstErrorIndex(String input)
```

- Return `-1` for balanced text.
- Return the zero-based index of the first closing delimiter with no matching opener or the wrong type.
- When all inspected closing delimiters match but one or more openers remain, return `input.length()` (the position just after the last character).
- Throw `IllegalArgumentException` for null. Keep O(n) time and O(n) extra space.

Examples: `"(x]"` returns `2`; `"(["` returns `2`; `"a[b]"` returns `-1`. Do not work on this extension if the core solution or tests remain unfinished.

### Optional verification checks

The `checks/java/` files are outside the active Maven test path. Write your own tests first. Then copy only checks for methods you implemented into `java/src/test/java/training/day02/`:

- `LinkedStackVerificationTest.java`
- `QueueWarmupVerificationTest.java`
- `DelimiterValidatorCoreTest.java`
- `DelimiterValidatorExtensionTest.java` — optional extension only

Keep your own tests. Run `sh ./mvnw test` in `java/`. Passing checks covers the tested cases; it does not prove the complexity claim.
