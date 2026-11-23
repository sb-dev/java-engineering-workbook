# Day 05 — Progressive hints

Open one level at a time. Try the exercise again before reading the next level.

## Java typing drills

1. A `PriorityQueue` removes the smallest element according to its comparator.
2. Use `Comparator.reverseOrder()` for the largest-first queue. A heap is not a sorted list: repeatedly call `poll()`.
3. Swap an array's positions by saving one value in a temporary variable. Validate indices before reading the array.

## Partitioning

1. Keep one region for values smaller than the pivot and one region not yet examined.
2. Take `values[low]` as the pivot. Scan `low + 1` through `high`, moving each smaller element toward the left.
3. Maintain a `nextSmaller` index. Swap each value smaller than the pivot into that position and advance it. Finally swap the pivot into `nextSmaller - 1`. Return that index.

## Largest K

1. You only need to remember the best `k` values seen so far.
2. Keep a min-heap of at most `k` elements. Its head is the smallest of the retained values.
3. Add elements until the heap is full. For every later value, replace the head only if the new value is larger. Drain the heap and reverse the result. Return early for `k == 0`.

## Spring JPA

1. Spring Data JPA can generate a query from the name of a repository method.
2. Replace the repository's temporary default implementation with a method declaration. Keep the full method name in `exercise.md`.
3. In the test, persist multiple accounts, call `flush()` and `clear()`, then assert that the returned account IDs and timestamps have the expected order.
