# Day 6 — Java exercises

**Goal:** Use recursion to understand an ordinary BST, then use Java's ordered collections for efficient time-range queries.

Java 21. No third-party runtime dependencies. Work in `training.day06.exercise`; keep `solution/` closed until your review.

## 1. Typing: nodes, recursion, and `TreeMap`

Sketch a node with a value and two child links from memory. Compare it with the supplied `RecursionWarmups.Node`. Use that class for the counting drill.

Complete this method in `RecursionWarmups`:

```java
public static int countNodes(Node root);
```

Rules:

- Return zero for a null root.
- Count every reachable node once.
- Do not change any node.

Examples: empty tree → `0`; root `5` with children `3` and `8` → `3`.

Then create a `TreeMap<Integer, String>` and type calls to `put`, `get`, `floorKey`, `ceilingKey`, and `subMap`. Explain what happens at each endpoint. You can experiment in a temporary test class.

## 2. Coding challenge: BST insertion and lookup

Complete `BinarySearchTree`:

```java
public void put(int key, String value);
public Optional<String> get(int key);
public int size();
```

Rules:

- Each node has an integer key, non-null string value, and left/right links.
- Keys in the left subtree are smaller. Keys in the right subtree are larger.
- Insert a missing key; replace the value when a key already exists.
- Increment the size only when inserting a **new** key.
- Return `Optional.empty()` when the key is absent.
- Throw `IllegalArgumentException` for a null value before changing the tree.
- Do not implement balancing, deletion, or traversal for the core task.

Example:

```text
put(5, "A"); put(3, "B"); put(8, "C"); put(3, "D")
get(3) -> Optional[D]
get(7) -> Optional.empty
size() -> 3
```

Test an empty tree, left/right branches, sorted keys, negative keys, replacement, absent keys, and the invalid value. Explain why lookup and insertion cost O(h) time, where h is the height. Recursive stack space is O(h).

**Optional:** Implement `List<Integer> keysInOrder()` to return a new list of all stored keys in ascending order. Use in-order traversal.

## 3. Coding challenge: timestamp ranges

Complete `TimelineIndex` using the provided `training.day06.common.Event` record:

```java
public void add(Event event);
public List<Event> between(Instant startInclusive, Instant endExclusive);
```

Rules:

- Store events in a `TreeMap<Instant, List<Event>>`.
- Several events can share a timestamp. Keep their insertion order.
- Return events sorted by timestamp (ascending).
- Include `startInclusive`. Exclude `endExclusive`.
- Equal bounds return an empty list.
- Reject a null event, null event fields, null range bound, or start after end with `IllegalArgumentException`.
- Do not modify an event. Return a **new list** that can be changed without affecting the index.
- Repeated event IDs are distinct occurrences; do not deduplicate them.

Example:

```text
add(A at 10:00), add(B at 10:05), add(C at 10:05), add(D at 10:10)
between(10:00, 10:10) -> [A, B, C]
between(10:05, 10:05) -> []
```

Test out-of-order additions, duplicate timestamps, exact bounds, empty index, reversed bounds, and output independence. Let u be the number of distinct timestamps and r the events returned. Target O(log u) map insertion and O(log u + r) query time. The index stores O(n) event references.

**Optional:** Implement `Optional<Event> latestAtOrBefore(Instant timestamp)` using `floorEntry()`. Return empty if there is no earlier or equal timestamp. Reject null with `IllegalArgumentException`. If events tie, choose the last inserted event.

## Tests and completion

Write your own JUnit tests in `src/test/java/training/day06/exercise/`, using names such as `MyBinarySearchTreeTest` and `MyTimelineIndexTest`.

Normal setup command: `sh ./mvnw test`.

After attempting the work and completing `../REVIEW.md`, run `sh ./mvnw -Dtest='*ReferenceCheck' test` to validate the independent reference code. The reference tests do **not** validate your solution.
