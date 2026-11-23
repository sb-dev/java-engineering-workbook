# Day 1 — Hints

Open only the section you need. Record the highest level used in `REVIEW.md`. Try again before opening the next level.

## 1. Optional Java syntax model

This example is not an exercise solution. Read it, hide it, then type your own class and tests.

```java
package training.day01;

public final class FormatExample {
    private FormatExample() {
    }

    public static String label(String value) {
        if (value == null) {
            throw new IllegalArgumentException("value must not be null");
        }
        return new StringBuilder("value=").append(value).toString();
    }
}
```

```java
package training.day01;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FormatExampleTest {
    @Test
    void formatsAValue() {
        assertThat(FormatExample.label("ready")).isEqualTo("value=ready");
    }

    @Test
    void rejectsNull() {
        assertThatThrownBy(() -> FormatExample.label(null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
```

Array loop forms:

```java
for (int value : values) {
    // Use each value.
}

for (int i = 0; i < values.length; i++) {
    // Use the index and values[i].
}
```

`StringBuilder.append(int)` appends the decimal representation of an integer. Array length is `values.length`, not `values.length()`.

## 2. Warmups

### Count — level 1

Keep one integer counter. Choose the comparison carefully: the threshold itself must count.

### Count — level 2

Check for null before reading the array. Visit each value once and increase the counter only when it qualifies.

### Join — level 1

An empty builder already gives the required empty result. The separator belongs between values.

### Join — level 2

With an indexed loop, add a comma before a value only when its index is greater than zero. Then append the value.

### Validation — level 1

Zero is valid. Throw before returning when the input is below zero.

### Validation — level 2

Use `assertThatThrownBy(() -> ...)` for the exception case. Put the call that should fail inside the lambda.

## 3. Binary search

### Level 1 — choose and keep an interval convention

You can represent the remaining candidates with two inclusive indices. The initial upper index is the last valid index. For an empty array, it is already below the lower index.

The invariant is: if a match remains, its index is inside the current search interval.

### Level 2 — remove the inspected position

Compare the middle value with the target. Sorted order tells you which half cannot contain a match.

On a non-match, exclude the middle position as well as the impossible half. Otherwise, a two-element interval can fail to shrink.

### Level 3 — bounds, progress, and overflow

For inclusive bounds, continue while the lower index is no greater than the upper index. Compute the midpoint using the lower index plus half the difference between the bounds. This avoids adding two potentially large indices.

Return immediately when the middle value matches. When the interval becomes empty, no match remains.

Compare integer values with `<`, `>`, or `==`. Subtracting one extreme integer from another can overflow.

## 4. Optional first-position extension

### Level 1

Finding a match does not prove it is the first match. Earlier duplicates can still exist.

### Level 2

Store the matching index as the best answer so far. Continue searching the remaining interval to its left.

### Level 3

Do not walk left one element at a time. Keep halving the search interval. Return the stored index when no candidates remain, or `-1` if you never found a match.

## 5. Spring drill

### Level 1 — class and constructor

Import `org.springframework.stereotype.Service`. Put `@Service` on `GreetingService`. Store the provided collaborator in a final field and assign it in the single constructor.

### Level 2 — behaviour

Check `name == null` before calling `name.isBlank()`. If neither condition applies, delegate to `formatter.format(name)`. Do not trim or rebuild the greeting in the service.

### Level 3 — test scope

Construct the service directly with `new GreetingFormatter()`. Use ordinary JUnit and AssertJ assertions. No application context or Mockito is needed to test this behaviour.

This unit test cannot show that Spring discovers or wires the component. A later context test will cover that separate concern.
