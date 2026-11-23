# Day 7 — Java exercises

**Goal:** Type array-based Java code, implement weighted Union-Find with full path compression, and process connections in order.

Use JDK 21. Work in `training.day07.exercise`. The `common/Connection.java` record is supplied. Keep the `solution/` package closed until after your attempt and review.

## 1. Typing: arrays, loops and validation

Complete `ArrayWarmups`:

```java
public static int[] initializeParents(int n);
public static int countMatches(int[] values, int target);
```

- `initializeParents(4)` returns `[0, 1, 2, 3]`; `initializeParents(0)` returns an empty array.
- Reject a negative `n` with `IllegalArgumentException`.
- `countMatches([4, -1, 4, 3], 4)` returns `2`.
- Reject a null array with `IllegalArgumentException`. Do not modify an input array.

Type the loops and conditionals from memory. Write one small JUnit test for each method.

## 2. Main challenge: Union-Find

Complete the provided `UnionFind` skeleton:

```java
public UnionFind(int n);
public int find(int node);
public boolean union(int a, int b);
public boolean connected(int a, int b);
public int componentSize(int node);
public int components();
```

**Contract**

- Nodes are the integers `0` through `n - 1`. Reject negative `n` with `IllegalArgumentException`; allow `n = 0`.
- Initially, each node is its own root, its component size is `1`, and there are `n` components.
- `find` follows parent links to a root and **compresses every node on that path directly to the root**.
- `union` connects two component roots. Attach the smaller component to the larger one, using component size as the weight. Return `true` only for a new merge.
- `connected` returns whether two nodes have the same root. `componentSize` returns the size of the node's component.
- Repeated or self-connections do not change component counts.
- Reject any node index outside `[0, n)` with `IndexOutOfBoundsException`.
- Track the current number of connected components. Do not expose internal arrays.

**Example**

```text
new UnionFind(5)       components() -> 5
union(0, 1)            true; components() -> 4
union(1, 2)            true; components() -> 3
connected(0, 2)        true
componentSize(2)       3
union(2, 0)            false; components() -> 3
```

Test an empty structure, disjoint nodes, indirect connections, self-connections, repeated unions, invalid indices, and component sizes. Check path compression on a path with two or more parent links. Root *identifiers* are implementation details; test connectivity and component sizes rather than assuming a specific root ID.

Complexity target: O(n) initialisation and O(n) space; nearly constant O(α(n)) amortised cost per operation after weighting and path compression. Here `α(n)` grows extremely slowly.

## 3. Coding challenge: connectivity events

Complete `ConnectionProcessor` using **your exercise `UnionFind`**:

```java
public static List<Integer> componentCounts(int nodes, List<Connection> connections);
```

- Process events in their given order.
- Append the component count after **every** event, including repeated or self-connections.
- Return a new result list. Do not change the input.
- Reject negative `nodes`, a null list, and null list entries with `IllegalArgumentException`.
- Reject invalid node indices through `UnionFind` with `IndexOutOfBoundsException`.

Example with six nodes:

```text
connections: (0,1), (2,3), (1,2), (4,4), (3,5)
result:      [5, 4, 3, 3, 2]
```

Explain why Union-Find fits **adding** connections, but not efficient arbitrary deletions. Compare this with a graph traversal when you need paths or must handle deleted edges.

**Optional extension** — implement:

```java
public static OptionalInt firstFullyConnected(int nodes, List<Connection> connections);
```

Return the **zero-based** index of the first event after which all nodes are connected. Return `OptionalInt.empty()` if this never occurs or if `nodes` is `0` or `1` (already connected before any event). Validate events processed up to the first completed connection; later events are not examined. Use the same invalid-input rules as the core task.

## Tests and solutions

Write exercise tests under `src/test/java/training/day07/exercise/` with names such as `MyUnionFindTest`. Run:

```sh
sh ./mvnw test
```

After completing `../REVIEW.md`, inspect `solution/` and run:

```sh
sh ./mvnw -Dtest='*ReferenceCheck' test
```

The reference checks test **reference code**, not your unfinished exercise. Normal `mvn test` runs the setup test and any `My...Test` files you write.
