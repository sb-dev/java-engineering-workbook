# Day 05 — Quicksort, Priority Queues and Persistence

Selected Princeton Algorithms §2.3–2.4, Java 21, and Spring Data JPA

Goal: partition arrays correctly, keep the largest values with a bounded heap, and test a real repository query.

## 1. Java essentials

**Priority queue.** A queue normally removes items in arrival order. A priority queue removes the highest-priority item. Java's `PriorityQueue` is a min-heap by default: it removes the smallest value first. Use a comparator to change the ordering.

```java
PriorityQueue<Integer> smallestFirst = new PriorityQueue<>();
PriorityQueue<Integer> largestFirst = new PriorityQueue<>(Comparator.reverseOrder());
smallestFirst.offer(7);
smallestFirst.offer(2);
smallestFirst.offer(9);
int next = smallestFirst.poll(); // 2
```

**Operations.** `offer()` inserts, `peek()` reads the head without removing it, and `poll()` removes the head. `peek()` and `poll()` return `null` for an empty queue. Insertion and removal take O(log n) time, while reading the head is O(1).

**Iteration is not sorted.** `for (int value : queue)` can visit elements in heap-array order. To obtain priority order, repeatedly call `poll()`.

**Comparators.** A comparator returns a negative number when its first argument comes first. Use `Integer.compare(a, b)` instead of `a - b`: subtraction can overflow for extreme integers.

**Array swapping.** Array indices run from `0` through `length - 1`. Save one element before overwriting it:

```java
int temporary = values[left];
values[left] = values[right];
values[right] = temporary;
```

## 2. Quicksort and partitioning

Quicksort chooses a **pivot**, puts it into its final sorted position, then sorts the two remaining ranges. The important first step is **partitioning**.

For this exercise, the pivot starts at `values[low]`. When partitioning ends at index `p`:

- `values[p]` equals the chosen pivot.
- Every item at indices `low` through `p - 1` is smaller than the pivot.
- Every item at indices `p + 1` through `high` is greater than or equal to the pivot.
- Values outside `[low, high]` remain unchanged.

The result does not need to be stable: equal values may change their relative positions.

**Worked trace.** Partition `[4, 2, 7, 4, 1]` around the first value, `4`:

1. Set the next smaller-value position to index 1.
2. Inspect `2`. It is smaller than `4`, so keep it on the left; the next position becomes 2.
3. Inspect `7` and the second `4`. Both stay in the unsorted right region.
4. Inspect `1`. Swap it with `7`: the array becomes `[4, 2, 1, 4, 7]`.
5. Swap the pivot `4` with the last smaller value `1`: `[1, 2, 4, 4, 7]`.

Return index 2. The left and right ranges are not guaranteed to be sorted for a general input, but the pivot is in the correct position.

**Correctness.** While scanning, keep two facts true: the accepted left region contains only values below the pivot, and all values after the scan index remain unexamined. Every iteration advances the scan. Swapping the pivot at the end completes the partition.

**Cost.** A partition visits each value once: O(m) time for a range of length `m`, with O(1) extra space. Repeated partitioning gives average O(n log n) quicksort time. Poor pivot choices can create one large range and one empty range at every step, giving O(n²). Random pivot selection reduces this risk.

## 3. Binary heaps

A binary heap is a complete tree kept inside an array. In a min-heap, each parent is no larger than either child. It does **not** mean every array element is globally sorted.

For a node at zero-based index `i`:

- Left child: `2 * i + 1`.
- Right child: `2 * i + 2`.
- Parent for `i > 0`: `(i - 1) / 2`.

**Insertion:** add the value at the end, then exchange it upward with larger parents until heap order returns. This is often called **swim**.

**Removal:** remove the root, move the last value to the root, then exchange it downward with the smaller child until heap order returns. This is often called **sink**.

The tree height is proportional to log n. This is why both operations take O(log n). `PriorityQueue` implements these heap operations for you.

## 4. Keep the largest K values

Suppose the input arrives one value at a time and you need the largest three values. Keep a min-heap of size at most three. The head is the smallest accepted value: the one to remove when a better value appears.

Input: `[7, 2, 9, 4, 9, 1]`, `k = 3`.

| Incoming value | Retained values (shown sorted for clarity) | Action |
| --- | --- | --- |
| 7 | `[7]` | Insert |
| 2 | `[2, 7]` | Insert |
| 9 | `[2, 7, 9]` | Insert |
| 4 | `[4, 7, 9]` | Replace 2 |
| 9 | `[7, 9, 9]` | Replace 4 |
| 1 | `[7, 9, 9]` | Ignore |

Drain the heap, then reverse the output to get `[9, 9, 7]`. The displayed retained values are a sorted *description* of the heap, not its guaranteed iteration order.

**Duplicates:** count each occurrence. **Input:** reject null and reject `k < 0` or `k > values.length`; `k = 0` returns an empty list. Do not change the input array.

**Cost:** inspect n values. Each insertion or removal costs O(log(k + 1)). The final drain costs O(k log(k + 1)). Since k ≤ n, total time is O(n log(k + 1)) for positive k, with O(k) extra space. For k = 1 the scan takes linear time. Sorting the whole input would cost O(n log n).

## 5. Spring Data JPA persistence

**Entity.** An `@Entity` represents a database record. `@Id` marks its primary key. `@GeneratedValue` asks the persistence provider to create an identifier. `@Column(nullable = false)` states that a column must not contain SQL null.

**Repository.** `JpaRepository<TransactionEntity, Long>` supplies basic save, find and delete methods. Spring Data JPA can derive a query from a method name:

```java
List<TransactionEntity> findByAccountIdOrderByCreatedAtDesc(String accountId);
```

This selects transactions for one account and sorts them newest first. Equal timestamps have no fixed order unless an extra sort key is specified.

**Focused test.** `@DataJpaTest` loads persistence-related configuration and uses an embedded database when one is on the test classpath. Tests normally run in a transaction that is rolled back afterward.

```java
entityManager.persist(first);
entityManager.persist(second);
entityManager.flush(); // Send pending changes to the database.
entityManager.clear(); // Remove managed objects from the in-memory context.
List<TransactionEntity> result = repository
        .findByAccountIdOrderByCreatedAtDesc("account-A");
```

Flushing and clearing checks the query against stored rows, not just objects still held in memory. Day 5 uses H2 to keep this drill independent of a running PostgreSQL server. The test does not prove PostgreSQL-specific behaviour.

## 6. Explain aloud

1. What does the returned partition index guarantee?
2. Why can a sorted array cause poor quicksort performance with a fixed pivot?
3. Why does top-K use a min-heap rather than a max-heap?
4. What does clearing the JPA persistence context test that a simple save does not?

## Sources (optional follow-up)

- Princeton §2.3 Quicksort: https://algs4.cs.princeton.edu/23quicksort/
- Princeton §2.4 Priority Queues: https://algs4.cs.princeton.edu/24pq/
- Java 21 `PriorityQueue`: https://docs.oracle.com/en/java/javase/21/docs/api/java.base/java/util/PriorityQueue.html
- Spring Data JPA query methods: https://docs.spring.io/spring-data/jpa/reference/jpa/query-methods.html
- Spring Boot data JPA tests: https://docs.spring.io/spring-boot/3.5/reference/testing/spring-boot-applications.html
