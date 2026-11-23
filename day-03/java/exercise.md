# Day 3 Java — Maps, sets and transaction grouping

**Goal:** Use Java hash collections to count values, preserve first-seen order, and group transactions without accepting conflicting IDs.

Open this independent Maven project with JDK 21. Run `sh ./mvnw test` before starting. The supplied setup test checks the build only. Complete the classes in `training.day03.exercise`, and write JUnit tests in the matching test package with names starting with `My`.

The `training.day03.solution` package contains reference answers and opt-in tests. Keep it closed until you finish your attempt and `../REVIEW.md`. Both exercise and solution code share the immutable `training.day03.common.Transaction` record.

## 1. Typing drill — frequency map

Complete `FrequencyCounter.count`:

```java
public static Map<String, Integer> count(List<String> values)
```

- Count each string with a `HashMap`. Include empty and blank strings.
- Use `getOrDefault()` to update a count.
- Return an empty map for an empty list.
- Reject a null list or any null element with `IllegalArgumentException`.
- Do not modify the input. Target O(n) average time and O(k) extra space for k distinct values.
- Do not assume a `HashMap` iteration order.

Example: `["a", "b", "a"]` produces `{a=2, b=1}` (key order is unspecified).

Test repeated values, blank strings, empty input, nulls, and unchanged input. Inspect entries with `entrySet()`.

## 2. Typing drill — first-seen distinct values

Complete `DistinctValues.uniqueInFirstSeenOrder`:

```java
public static List<String> uniqueInFirstSeenOrder(List<String> values)
```

- Use a `HashSet` to track seen values and a separate list for the output.
- Keep only the first occurrence of each string, in encounter order.
- Return a new empty list for empty input. Reject a null list or null element with `IllegalArgumentException`.
- Do not modify the input. Target O(n) average time and O(n) extra space.

Example: `["red", "blue", "red", "green", "blue"]` becomes `["red", "blue", "green"]`.

Test empty input, duplicates, nulls, blank strings, order, and unchanged input. Do not build the result by iterating the set.

## 3. Princeton concepts — hashing and searching

Read [the lesson](../LESSON.md). It explains hash collisions, `equals()` and `hashCode()`, separate chaining, linear probing, average costs, Java 21 collections, and the Spring drill. No external reading is required.

Explain aloud:

1. Why can distinct keys have the same hash code? Why must equal keys have equal hash codes?
2. Why does O(1) average lookup not guarantee O(1) worst-case lookup?
3. When would you use `getOrDefault()`, `putIfAbsent()`, and `computeIfAbsent()`?
4. How does a set help remove duplicates without deciding output order?

Trace by hand:

1. Count `["A", "B", "A", "C", "B"]`. Record each map update.
2. Remove duplicates from the same input. Record each `seen.add()` result.
3. For `t1/A`, `t2/B`, `t1/A`, `t1/C`, record accepted IDs and groups. The third record repeats; the fourth conflicts.

## 4. Main challenge — group transactions by account

A payment service receives a batch. Group accepted transactions by account. Ignore an exact repeat, but reject an ID that later refers to different data.

The project supplies:

```java
public record Transaction(String transactionId, String accountId, long amountPence) {}
```

Complete `TransactionGrouper.groupByAccount`:

```java
public static Map<String, List<Transaction>> groupByAccount(
    List<Transaction> transactions)
```

### Contract

- Map each account ID to its accepted transactions in original encounter order.
- Keep the first record for each `transactionId`. Ignore a later record if all three fields are equal.
- Throw `IllegalArgumentException` if a later record with the same ID changes the account or amount.
- Throw `IllegalArgumentException` for a null input list, null record, null/blank transaction ID, or null/blank account ID. `String.isBlank()` also rejects whitespace-only IDs.
- Return an empty map for empty input. Zero and negative amounts are valid.
- Do not modify the input or its records. Result maps and lists may be mutable.
- Do not assume account-key iteration order. Use `HashMap` and `computeIfAbsent()`.
- Target O(n) average time and O(n) extra space; collisions can make the worst case slower.

Example:

| Position | Transaction | Action |
| ---: | --- | --- |
| 1 | `t1/A/500` | Keep in A |
| 2 | `t2/B/-100` | Keep in B |
| 3 | `t3/A/200` | Keep after t1 in A |
| 4 | `t1/A/500` | Ignore exact repeat |

Result: `A → [t1, t3]`, `B → [t2]`. A later `t1/B/500` or `t1/A/600` must throw.

### Pairing flow

1. Repeat the contract aloud. Distinguish a repeated ID from a repeated amount.
2. Write tests for grouping, encounter order, exact repeats, and conflicting IDs.
3. Use one map to remember the first transaction for each ID and another for account groups.
4. Add empty and invalid-input tests. Explain the invariant and complexity.

**Invariant:** After each accepted input, the ID map holds the first full record for each ID. Each account list holds exactly those first records in encounter order. An exact repeat changes nothing; a conflict fails immediately.

### Optional extension — account totals

Complete `TransactionGrouper.totalsByAccount` only after the core method and tests pass:

```java
public static Map<String, Long> totalsByAccount(
    List<Transaction> transactions)
```

- Apply the same validation and duplicate-ID rules as grouping.
- Sum only accepted amounts, including negative values.
- Use `Math.addExact(long, long)` so overflow throws `ArithmeticException`.
- Return an empty map for empty input. Target O(n) average time and O(n) extra space.

Example: `t1/A/500`, `t2/A/-100`, `t1/A/500` gives `A → 400`, not 900.

## Reference checks

Write and run your own tests first. The solution tests end in `ReferenceCheck` and are excluded from ordinary `mvn test`.

After completing the review, run:

```sh
sh ./mvnw -Dtest='*ReferenceCheck' test
```

This checks the supplied solution, **not** your exercise package. Record your own test results in `../REVIEW.md`.
