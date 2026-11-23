# Day 05 — Plain Java exercises

Use Java 21. Implement each class under `src/main/java/training/day05/exercise/`. Keep reference code under `solution/` closed until you finish.

Run `./mvnw test` to check the supplied setup test before coding. Write your own `My...Test` classes under `src/test/java/training/day05/exercise/` and run them as you work. Optional example tests are under `checks/optional/`; copy only the tests you have attempted. After completing your review, run reference tests with `./mvnw -Dtest='*ReferenceCheck' test`.

## 1. Priority-queue typing drills

In `HeapDrills`, implement:

```java
public static List<Integer> ascending(int[] values);
public static List<Integer> descending(int[] values);
public static void swap(int[] values, int left, int right);
```

- Return all values in ascending or descending order by draining an appropriate `PriorityQueue`.
- Both ordering methods keep duplicate values and leave the array unchanged. The swap method changes the array in place.
- Throw `IllegalArgumentException` for null arrays or invalid swap indices.
- Swapping the same position is valid.

Example: `[5, 2, 5, -1]` becomes `[-1, 2, 5, 5]` ascending or `[5, 5, 2, -1]` descending.

Write tests for empty input, duplicates, and the limits of `int`.

## 2. Partition a range

Implement in `Partition`:

```java
public static int partition(int[] values, int low, int high);
```

- `low` and `high` are inclusive indices of a **nonempty** range.
- Choose the original `values[low]` as the pivot.
- Partition in place. The returned pivot index `p` must satisfy `low <= p <= high`.
- Every value before `p` within the range is **less than** the pivot; every value after `p` is **greater than or equal to** it.
- Do not change values outside `[low, high]`.
- Reject null arrays, empty ranges, out-of-range indices, and `low > high` with `IllegalArgumentException`.
- Target O(high - low + 1) time and O(1) extra space.

Example: `[4, 2, 7, 4, 1]` yields `[1, 2, 4, 4, 7]` and returns index `2` under the expected partition approach. Other valid arrangements may exist if they satisfy the contract.

Test duplicates, a single element, sorted inputs, reverse order, negative values, and a subrange inside a larger array.

**Optional extension:** Implement `Partition.quickSort(int[] values)` in place with your partition function. Accept an empty array. Reject null with `IllegalArgumentException`. Explain the worst case for a first-element pivot.

## 3. Return the largest K values

Implement in `TopK`:

```java
public static List<Integer> largestK(int[] values, int k);
```

- Return exactly `k` values, in descending order.
- Keep duplicate occurrences.
- `k = 0` returns an empty list.
- Reject null input or `k < 0` or `k > values.length` with `IllegalArgumentException`.
- Do not change the input.
- Use a min-heap containing at most `k` items.
- Target O(n log(k + 1)) time for positive `k`, including the final output ordering, O(k) extra space.

Example: `largestK(new int[] {7, 2, 9, 4, 9, 1}, 3)` returns `[9, 9, 7]`.

Test empty input, `k = 0`, `k = 1`, `k = n`, duplicates, negative values, integer limits, and invalid `k`.

**Optional extension:** Complete `TopKTracker(int k)`, `add(int value)`, and `List<Integer> largest()` for values that arrive one at a time. Reject negative k. Return a descending snapshot of up to k values seen so far. A read must preserve the tracker for later additions. With k = 0 every snapshot is empty.

## Finish

Explain why the partition is correct and why top-K uses a min-heap. State which tests you ran and whether they passed. Complete `../REVIEW.md`.
