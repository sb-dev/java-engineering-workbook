# B15 — A memory-bounded integer set

Start with [`BoundedIntSet`](../src/main/java/training/day08/exercise/boundedset/BoundedIntSet.java). Write tests under `src/test/java/training/day08/exercise/boundedset/`.

Store membership without one object per integer.

## Task

Implement the set using the supplied API. Exercise both sides of the word boundary at 63 and 64. Compare a sequence of operations with a seeded reference set in your tests. Discuss sparse IDs after the core passes.

## API

```java
public BoundedIntSet(int universeSize)
public boolean add(int value)
public boolean contains(int value)
public boolean remove(int value)
public int size()
public long storageBytes()
```

## Contract

- `universeSize` is in 0–1,000,000. Valid values are `0 <= value < universeSize`.
- `add` returns true only when it inserts a new value. `remove` returns true only when it removes an existing value.
- `size` counts present values. Repeated operations must not change the count.
- Store bits in a `long[]`. Do not use a boxed set, list or one boolean per value.
- Each membership operation takes constant time. `storageBytes` reports only the array's word payload: `8 * ceil(universeSize / 64)`. It does not report JVM object headers or total heap use.
- The empty universe has size and payload zero. All membership operations then reject their value.
- An invalid universe causes `IllegalArgumentException`. An out-of-range value causes `IndexOutOfBoundsException`.
- Concurrent access is outside the core contract.

## Example

A universe of 65 values uses 16 payload bytes. Adding 0 and 64 gives size 2. Adding 64 again returns false.

## Tests to write

Cover values 0, 63, 64 and the last valid value; duplicates; removal; invalid values; empty universe; a seeded comparison against `HashSet<Integer>`.

## Design follow-up

Failure trace: a negative value arrives. Reject it before computing the array index or shift.

Changed requirement: the IDs become sparse 64-bit numbers. Explain why allocating one bit for every possible ID is no longer suitable. Compare a hash set with a compressed bitmap or an external sorted stream. State the memory budget before choosing.

## After your attempt

Record your result in the [review](../../REVIEW.md) first.

[Hints](../../HINTS.md#b15--integer-membership) · [Detailed solution](../../solutions/b15-a-memory-bounded-integer-set.md) · [Reference implementation](../src/main/java/training/day08/solution/boundedset/BoundedIntSet.java) · [Reference check](../src/test/java/training/day08/solution/boundedset/BoundedIntSetReferenceCheck.java)

From `day-08/java/`, run `sh ./mvnw -Dtest=BoundedIntSetReferenceCheck test`.
