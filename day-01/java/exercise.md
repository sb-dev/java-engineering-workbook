# Day 1 Java exercises

Paths below start in the day folder unless the instructions name another directory.

## 1. Java typing — 25 minutes

Create `java/src/main/java/training/day01/JavaWarmups.java`. Use package `training.day01`. Define a `public final` class named `JavaWarmups` with a private constructor.

Create `MyJavaWarmupsTest.java` in `java/src/test/java/training/day01/`. Use JUnit `@Test` and AssertJ assertions. This name keeps your tests separate from the supplied verification tests. If you need a syntax model, open the first section of [the hints](../HINTS.md). Hide it before typing.

### Drill A — Count values at or above a threshold · 8 minutes

Implement this public static method using a loop:

```java
public static int countAtLeast(int[] values, int threshold)
```

- Count values greater than or equal to `threshold`.
- Return `0` for an empty array.
- Throw `IllegalArgumentException` for a null array.
- Do not modify the array.

Examples: `countAtLeast(new int[]{4, -1, 7, 4}, 4)` returns `3`. A threshold of `8` returns `0` for the same array.

Write tests for a normal case and an empty array. Add a null-input test if time permits.

### Drill B — Build a comma-separated string · 9 minutes

Implement this public static method using a loop and `StringBuilder`:

```java
public static String joinWithComma(int[] values)
```

- Put one comma between values. Do not add spaces or a trailing comma.
- Return `""` for an empty array.
- Throw `IllegalArgumentException` for a null array.
- Do not modify the array.

Examples: `[3, -1, 5]` becomes `"3,-1,5"`. `[7]` becomes `"7"`.

Write tests for multiple values, one value, and an empty array.

### Drill C — Validate an argument · 8 minutes

Implement this public static method:

```java
public static int requireNonNegative(int value)
```

Return `value` unchanged when it is zero or positive. Throw `IllegalArgumentException` when it is negative.

Write tests for zero, a positive value, and a negative value. Use an exception assertion for the negative case.

Run your tests. Record syntax lookups and compiler errors in `REVIEW.md`.

## 2. Algorithms: introduction and analysis — 30 minutes

### Read selectively · 15 minutes

Read [Day 1 — Java Programming Model and Algorithm Analysis](../LESSON.md).

The note covers the Java syntax and algorithm analysis needed today. It is a focused selection from Princeton Algorithms, not the full modules or programming assignment. Use standard Java in this pack; do not add the Princeton `algs4` library.

Answer aloud:

1. How does the work in a linear scan change when the input size doubles?
2. Why can a comparison in binary search remove about half of the remaining candidates?
3. What input property makes that removal valid?
4. What extra memory does an iterative binary search need?

### Trace by hand · 15 minutes

Use `[2, 5, 8, 12, 16, 23, 38]`. Search for `16`, then search for `15`.

For each loop iteration, write the lower index, upper index, middle index, value inspected, and next search interval. Use one interval convention consistently.

State a loop invariant: a fact that stays true before each iteration. Then explain why the search must stop.

Close the reading and trace before starting the coding challenge.

## 3. Coding challenge — 70 minutes

### Scenario

A system stores integer identifiers in sorted order. Implement a lookup that returns the position of a requested identifier.

Create `java/src/main/java/training/day01/BinarySearch.java`. Use package `training.day01`. Define a `public final` class named `BinarySearch` with a private constructor.

Write your tests in `java/src/test/java/training/day01/MyBinarySearchTest.java`.

Implement this public static method:

```java
public static int findAny(int[] sortedValues, int target)
```

### Contract

- Input is sorted in nondecreasing order. Equal values are allowed.
- Return any index containing `target`.
- Return `-1` when `target` is absent, including for an empty array.
- Throw `IllegalArgumentException` for a null array.
- Do not modify the input.
- Use an iterative binary search with O(log n) worst-case time and O(1) extra space.
- Do not use `Arrays.binarySearch`, streams, or a sorting method.

Sorted input is a caller precondition: a rule the caller must satisfy. Do not scan the array to check its order. That scan would add O(n) work. Behaviour for unsorted input is outside this exercise's contract.

| Input | Target | Accepted result |
| --- | ---: | --- |
| `[2, 5, 8, 12, 16, 23, 38]` | 16 | `4` |
| `[2, 5, 8, 12, 16, 23, 38]` | 15 | `-1` |
| `[4, 4, 4]` | 4 | `0`, `1`, or `2` |
| `[]` | 4 | `-1` |

### Work as if you were pairing

- **Up to 10 minutes:** Restate the contract and resolve any remaining ambiguity. Confirm the duplicate, missing-value, null, and sort-order rules. Explain your approach and choose examples. Start coding earlier if you and your partner are aligned.
- **35 minutes:** Implement the smallest working solution. Write and run tests as you go. Explain important choices without narrating every keystroke.
- **15 minutes:** Check edge cases. Attempt the extension only if the core behaviour works.
- **10 minutes:** Run the relevant tests. Explain the invariant, termination, time complexity, and extra space. State any unfinished work.

Test empty and single-element arrays, first and last positions, absent values below and above the range, absent values between elements, duplicates, negative values, and null input. Check that the input stays unchanged. Include `Integer.MIN_VALUE` and `Integer.MAX_VALUE` in at least one test.

For duplicate input, check that the returned index is valid and contains the target. Do not require the first matching position for `findAny`.

If you get stuck, name the problem aloud. Open one hint at a time and record the level used. Accept a hint as part of the pairing exercise.

### Optional extension — first matching position

Add this public static method without changing `findAny`:

```java
public static int firstIndexOf(int[] sortedValues, int target)
```

Keep the core contract, but return the first matching index when duplicates exist. Retain O(log n) time and O(1) extra space. For `[1, 4, 4, 4, 9]` and target `4`, return `1`.

Do not scan left through duplicates. Record the extension as unattempted if the core task consumes the time limit.

### Optional checks after your own attempt

The `checks/java/` folder contains additional tests. They are outside the active test source folder so they do not replace your test-writing practice.

Copy only the checks for methods you have implemented into `java/src/test/java/training/day01/`:

- `JavaWarmupsTest.java` — all three warmups.
- `BinarySearchCoreTest.java` — `findAny` only.
- `BinarySearchExtensionTest.java` — `firstIndexOf`; leave this file unused if you skip the extension.

Run `sh ./mvnw test` from `java/`, or `./mvnw.cmd test` on Windows. Keep your own tests as well. The supplied test names are reserved; use different names for your own test classes.

Passing these checks is evidence for the tested cases. It is not a proof of correctness or time complexity.
