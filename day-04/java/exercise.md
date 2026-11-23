# Day 4 Java — Comparators and stable mergesort

**Goal:** Type comparator syntax fluently and implement a stable comparison sort without changing input lists.

Open this Maven project with JDK 21. Run `sh ./mvnw test` before starting. The setup test checks the build only. Put your code in `training.day04.exercise` and your JUnit tests in the matching test package, with names starting with `My`.

The `training.day04.solution` package contains reference answers. Keep it closed until after the review. Do not copy it into the exercise package.

## 1. Comparator warmup

The project supplies this record:

```java
public record Event(String id, int priority) {}
```

Complete `SortWarmups.sortByPriorityThenId`:

```java
public static List<Event> sortByPriorityThenId(List<Event> events)
```

- Sort by ascending `priority`. For equal priorities, sort by ascending `id` using natural String order.
- Use `Comparator.comparingInt`, `thenComparing`, and method references.
- Return a new list. Do not change the input.
- Return an empty list for empty input. Reject a null list, null event, or null ID with `IllegalArgumentException`.
- Negative priorities and blank but non-null IDs are valid.

Example: `[(b,2), (x,1), (a,2)]` becomes `[(x,1), (a,2), (b,2)]`.

Write tests for ties, negative priorities, empty input, nulls, and unchanged input.

## 2. Merging challenge

Complete `StableMergeSort.mergeSorted`:

```java
public static <T> List<T> mergeSorted(
    List<T> left, List<T> right, Comparator<? super T> comparator)
```

- Both input lists are already sorted using the supplied comparator. This is a **precondition**; you do not need to verify it.
- Return a new sorted list containing every element from both lists, including duplicates.
- Preserve each input list's internal order. When the next items compare equally, choose the item from **left** first.
- Accept empty lists. Reject null lists, a null comparator, or any null element with `IllegalArgumentException`.
- Do not modify either input. Target O(m+n) time and O(m+n) extra space.

Example: `left=[(L1,2),(L2,4)]`, `right=[(R1,2),(R2,3)]`, comparing by priority, returns `[L1,R1,R2,L2]`.

Test empty sides, unequal lengths, equal keys across sides, negative keys, and unchanged inputs.

## 3. Core challenge — stable mergesort

Complete `StableMergeSort.mergeSort`:

```java
public static <T> List<T> mergeSort(
    List<T> values, Comparator<? super T> comparator)
```

- Return a new list in ascending comparator order.
- Preserve the relative order of items with equal comparator keys. Test this with `Event` IDs and a comparator that uses **priority only**.
- Return an empty list for empty input. Handle one item, already-sorted, reverse-sorted, duplicate, and negative-key inputs.
- Reject a null list, null comparator, or null element with `IllegalArgumentException`.
- Do not modify the input. Implement top-down mergesort using your `mergeSorted` method. Do not call `List.sort` or `Collections.sort` here.
- Target O(n log n) worst-case time and O(n) peak extra space.

**Invariant:** Before each comparison in a merge, the result is sorted and contains all items consumed so far. Each input cursor points to the smallest remaining item in that sorted half. Equal items from the left half must be selected first.

### Pairing flow

1. Explain stability. Show how two events with equal priority must keep their original ID order.
2. Test `mergeSorted` with two short lists. Implement its two-index scan.
3. Test and implement the recursive `mergeSort` method.
4. Add empty, singleton, duplicate, null and non-mutation tests. Explain the recurrence and stop at the block limit.

### Optional extension — bottom-up mergesort

```java
public static <T> List<T> bottomUpMergeSort(
    List<T> values, Comparator<? super T> comparator)
```

Merge adjacent runs with widths 1, 2, 4, and so on. Preserve all core validation and stability rules. Target O(n log n) worst-case time and O(n) peak extra space. Do this only after the core implementation works.

## Reference checks

Write your own tests before opening the reference. The solution tests have names ending in `ReferenceCheck`, so they do not run during ordinary `mvn test`.

After completing the review, run:

```sh
sh ./mvnw -Dtest='*ReferenceCheck' test
```

This checks the supplied **solution**, not your exercise package. Record your own test results in `../REVIEW.md`.
